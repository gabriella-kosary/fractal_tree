import java.awt.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.*;

public class FractalTree extends Canvas {
    /* Variables with class-wide visibility */
    private static boolean slowMode;
    private static final int MAX_THREAD_COUNT = 128;
    private static ExecutorService pool;
    private static AtomicInteger threadCount;
    private static final int MAX_CAPACITY = 256;
    private static BlockingQueue<DrawInformation> infos;

    /* Recursive function for calculating all drawcalls for the fractal tree */
    public void makeFractalTree(int x, int y, int angle, int height) {

        if (slowMode) {
            try {Thread.sleep(100);}
            catch (InterruptedException ie) {ie.printStackTrace();}
        }

        if (height == 0) {
            threadCount.addAndGet(-1);
            synchronized (threadCount) {
                threadCount.notify();
            }
            return;
        }

        int x2 = x + (int)(Math.cos(Math.toRadians(angle)) * height * 8);
        int y2 = y + (int)(Math.sin(Math.toRadians(angle)) * height * 8);
        Color color;
        if (height < 5 ) color = Color.GREEN;
        else color = Color.BLACK;
        DrawInformation info = new DrawInformation(x, y, x2, y2, color);
        try {
            infos.put(info);
        } catch (InterruptedException e) {
            System.out.println("Exception: " + e);
        }

        pool.submit(() -> {
            threadCount.addAndGet(1);
            makeFractalTree(x2, y2, angle-20, height-1);
        });
        makeFractalTree(x2, y2, angle+20, height-1);
    }

    /* Code for EDT */
    /* Must only contain swing code (draw things on the screen) */
    /* Must not contain calculations (do not use math and compute libraries here) */
    /* No need to understand swing, a simple endless loop that draws lines is enough */
    @Override
    public void paint(Graphics g) {
        while(true) {
            if(!infos.isEmpty()) {
                DrawInformation info;
                try {
                    info = infos.take();
                    int x1 = info.x1Get();
                    int y1 = info.y1Get();
                    int x2 = info.x2Get();
                    int y2 = info.y2Get();
                    Color color = info.colorGet();

                    g.setColor(color);
                    g.drawLine(x1, y1, x2, y2);
                } catch (InterruptedException e) {
                    System.out.println("Excption: " + e);
                }
            }
        }
    }

    /* Code for main thread */
    public static void main(String args[]) throws Exception {
        /* Parse args */
        slowMode = args.length != 0 && Boolean.parseBoolean(args[0]);

        pool = Executors.newFixedThreadPool(MAX_THREAD_COUNT);

        /* Initialize graphical elements and EDT */
        FractalTree tree = new FractalTree();
        JFrame frame = new JFrame();
        frame.setSize(800,600);
        frame.setVisible(true);
        frame.add(tree);

        threadCount = new AtomicInteger(1);
        infos = new LinkedBlockingQueue<>(MAX_CAPACITY);
        pool.submit(() -> {
            tree.makeFractalTree(390, 480, -90, 10); 
        });

        synchronized (threadCount) {
            while(threadCount.get() != 0) {
                threadCount.wait(); // can throw InterruptedException
            }
        }
        
        /* Log success as last step */
        pool.shutdown();
        //pool.awaitTermination(10, TimeUnit.SECONDS);    
        System.out.println("Main has finished");
    }
}
