import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class MouseMover {

    // Variable para pausar o reanudar el movimiento del mouse
    private static volatile boolean enPausa = false;

    // Etiqueta para mostrar el tiempo restante
    private static JLabel tiempoRestanteLabel = new JLabel("Tiempo restante: 60 segundos");

    public static void main(String[] args) {
        try {
            Robot robot = new Robot();

            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            GraphicsDevice[] screens = ge.getScreenDevices();

            if (screens.length < 1) {
                System.out.println("No hay pantallas conectadas.");
                return;
            }

            Rectangle[] pantallas = new Rectangle[screens.length];
            for (int i = 0; i < screens.length; i++) {
                pantallas[i] = screens[i].getDefaultConfiguration().getBounds();
            }

            JFrame frame = crearFrameInvisible();
            registrarTeclaSalida(frame);
            crearVentanaDeControl();

            System.out.println("Presiona la tecla Q para salir del programa.");

            while (true) {
                for (int i = 0; i < pantallas.length; i++) {
                    if (pantallas[i] != null) {
                        while (enPausa) {
                            Thread.sleep(500);
                        }

                        mostrarIndicador(pantallas[i], "Pantalla " + (i + 1));
                        moverYClickear(robot, frame, pantallas[i], i + 1);
                        esperar(60);
                    } else {
                        System.out.println("No hay pantalla " + (i + 1) + " conectada.");
                    }
                }
            }

        } catch (AWTException | InterruptedException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static JFrame crearFrameInvisible() {
        JFrame frame = new JFrame();
        frame.setUndecorated(true);
        frame.setOpacity(0.0f);
        frame.setBounds(0, 0, 1, 1);
        frame.setFocusable(true);
        frame.setVisible(true);
        return frame;
    }

    private static void registrarTeclaSalida(JFrame frame) {
        KeyboardFocusManager manager = KeyboardFocusManager.getCurrentKeyboardFocusManager();
        manager.addKeyEventDispatcher(e -> {
            if (e.getKeyCode() == KeyEvent.VK_Q && e.getID() == KeyEvent.KEY_PRESSED) {
                System.out.println("Tecla Q presionada. Saliendo...");
                System.exit(0);
                return true;
            }
            return false;
        });
    }

    private static void crearVentanaDeControl() {
        JFrame controlFrame = new JFrame("Control de Movimiento");
        controlFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        controlFrame.setSize(250, 150);
        controlFrame.setLayout(new FlowLayout());

        JButton pausarBtn = new JButton("Pausar");
        JButton reanudarBtn = new JButton("Reanudar");

        pausarBtn.addActionListener(e -> {
            enPausa = true;
            System.out.println("Movimiento pausado.");
        });

        reanudarBtn.addActionListener(e -> {
            enPausa = false;
            System.out.println("Movimiento reanudado.");
        });

        controlFrame.add(pausarBtn);
        controlFrame.add(reanudarBtn);
        controlFrame.add(tiempoRestanteLabel); // Agrega el label al panel

        controlFrame.setAlwaysOnTop(true);
        controlFrame.setVisible(true);
    }

    private static void moverYClickear(Robot robot, JFrame frame, Rectangle bounds, int pantalla) {
        frame.setBackground(Color.RED);
        frame.setBounds(bounds);
        frame.repaint();

        moveMouseSmoothly(robot, bounds.x + bounds.width / 2, bounds.y + bounds.height / 2);

        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);

        System.out.println("Te encuentras en la pantalla " + pantalla + ".");
    }

    private static void esperar(int segundos) throws InterruptedException {
        while (segundos > 0) {
            while (enPausa) {
                Thread.sleep(500);
            }
            String mensaje = "Tiempo restante: " + segundos + " segundos";
            System.out.println(mensaje);
            tiempoRestanteLabel.setText(mensaje); // Actualiza el label en la GUI
            Thread.sleep(1000);
            segundos--;
        }
    }

    private static void moveMouseSmoothly(Robot robot, int targetX, int targetY) {
        Point currentPosition = MouseInfo.getPointerInfo().getLocation();
        int startX = currentPosition.x;
        int startY = currentPosition.y;
        int steps = 100;

        for (int i = 1; i <= steps; i++) {
            int x = startX + (targetX - startX) * i / steps;
            int y = startY + (targetY - startY) * i / steps;
            robot.mouseMove(x, y);
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private static void mostrarIndicador(Rectangle bounds, String mensaje) {
        JWindow indicador = new JWindow();
        JLabel label = new JLabel(mensaje, SwingConstants.LEFT);
        label.setFont(new Font("Arial", Font.BOLD, 18));
        label.setForeground(Color.WHITE);
        label.setBackground(new Color(0, 0, 0, 180));
        label.setOpaque(true);
        indicador.getContentPane().add(label);

        int ancho = 200;
        int alto = 50;
        int margenX = 20;
        int margenY = 20;
        indicador.setBounds(bounds.x + margenX, bounds.y + margenY, ancho, alto);

        indicador.setAlwaysOnTop(true);
        indicador.setVisible(true);

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        indicador.setVisible(false);
        indicador.dispose();
    }
}

