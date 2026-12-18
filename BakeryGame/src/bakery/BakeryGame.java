package bakery;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Новогодняя игра для пекарни «Снежный каравай».
 * С неба падают пряники и снежинки. Пряник нужно поймать щелчком мыши:
 * +1 очко. Упавший пряник отнимает одну жизнь. Снежинки трогать не нужно:
 * щелчок по снежинке отнимает очко.
 */
public class BakeryGame extends JPanel {

    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;

    /** Падающий предмет. */
    private static class Item {
        int x, y, speed;
        boolean gingerbread; // true - пряник, false - снежинка
    }

    private final ArrayList<Item> items = new ArrayList<>();
    private final Random random = new Random();
    private final Timer timer;

    private Image logo, gingerbread, snowflake, gameOver;
    private int score = 0;
    private int lives = 3;
    private int tick = 0;
    private boolean over = false;

    public BakeryGame() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        loadImages();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                onClick(e.getX(), e.getY());
            }
        });

        // обновление игры примерно 60 раз в секунду
        timer = new Timer(16, e -> update());
        timer.start();
    }

    private void loadImages() {
        try {
            logo = ImageIO.read(new File("images/logo.png"));
            gingerbread = ImageIO.read(new File("images/gingerbread.png"));
            snowflake = ImageIO.read(new File("images/snowflake.png"));
            gameOver = ImageIO.read(new File("images/gameover.png"));
        } catch (IOException ex) {
            System.out.println("Не удалось загрузить картинки: " + ex.getMessage());
        }
    }

    private void onClick(int mx, int my) {
        if (over) {
            restart();
            return;
        }
        // проверяем предметы сверху вниз: сначала те, что нарисованы последними
        for (int i = items.size() - 1; i >= 0; i--) {
            Item it = items.get(i);
            Image img = it.gingerbread ? gingerbread : snowflake;
            if (mx >= it.x && mx <= it.x + img.getWidth(null)
                    && my >= it.y && my <= it.y + img.getHeight(null)) {
                if (it.gingerbread) {
                    score++;
                } else if (score > 0) {
                    score--;
                }
                items.remove(i);
                return;
            }
        }
    }

    private void update() {
        if (!over) {
            tick++;
            // новый предмет раз в 40 тактов, чем больше очков, тем чаще
            int period = Math.max(15, 40 - score);
            if (tick % period == 0) {
                Item it = new Item();
                it.gingerbread = random.nextInt(100) < 70;
                it.x = random.nextInt(WIDTH - 100);
                it.y = -110;
                it.speed = 2 + random.nextInt(3) + score / 10;
                items.add(it);
            }
            for (int i = items.size() - 1; i >= 0; i--) {
                Item it = items.get(i);
                it.y += it.speed;
                if (it.y > HEIGHT) {
                    if (it.gingerbread) {
                        lives--;
                        if (lives <= 0) {
                            over = true;
                        }
                    }
                    items.remove(i);
                }
            }
        }
        repaint();
    }

    private void restart() {
        items.clear();
        score = 0;
        lives = 3;
        tick = 0;
        over = false;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // фон: зимнее небо и снежная земля
        g.setColor(new Color(24, 52, 96));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        g.setColor(new Color(235, 245, 255));
        g.fillRect(0, HEIGHT - 30, WIDTH, 30);

        // предметы
        for (Item it : items) {
            g.drawImage(it.gingerbread ? gingerbread : snowflake, it.x, it.y, null);
        }

        // логотип и название пекарни
        g.drawImage(logo, 10, 10, 90, 90, null);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 22));
        g.drawString("Пекарня «Снежный каравай»", 110, 40);
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));
        g.drawString("С Новым годом! Лови пряники, снежинки не трогай", 110, 68);

        // счёт и жизни
        g.setFont(new Font("SansSerif", Font.BOLD, 22));
        g.setColor(new Color(255, 215, 120));
        g.drawString("Очки: " + score, 640, 40);
        g.drawString("Жизни: " + lives, 640, 70);

        if (over) {
            g.drawImage(gameOver, (WIDTH - 500) / 2, (HEIGHT - 200) / 2, null);
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 22));
            g.drawString("Ваш результат: " + score, 300, HEIGHT / 2 + 130);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Пекарня «Снежный каравай» — новогодняя игра");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new BakeryGame());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);
            frame.setVisible(true);
        });
    }
}
