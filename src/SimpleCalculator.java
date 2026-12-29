import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * SimpleCalculator.java
 * A beginner-friendly calculator built with Java Swing.
 *
 * CONCEPTS USED IN THIS FILE:
 *  - Classes and objects
 *  - Inheritance (extends JFrame)
 *  - Interfaces (implements ActionListener)
 *  - Arrays
 *  - Switch statement
 *  - String handling
 *  - Basic GUI with Swing (JFrame, JButton, JTextField, JPanel)
 *  - Layout managers (BorderLayout, GridLayout)
 */
public class SimpleCalculator extends JFrame implements ActionListener {

    // ─────────────────────────────────────────────
    // FIELDS (the data our calculator keeps track of)
    // ─────────────────────────────────────────────

    private JTextField display;   // The screen that shows numbers
    private double firstNumber;   // First number the user types
    private double secondNumber;  // Second number the user types
    private String operator;      // The chosen operation (+, -, *, /)
    private boolean startNewInput;// True when the next digit should clear the screen

    // ─────────────────────────────────────────────
    // CONSTRUCTOR — sets up the whole window
    // ─────────────────────────────────────────────
    public SimpleCalculator() {

        // --- Window settings ---
        setTitle("Simple Calculator");
        setSize(320, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        setLocationRelativeTo(null); // open in center of screen

        // --- Initial state ---
        firstNumber  = 0;
        operator     = "";
        startNewInput = true;

        // ── Display (the text box at the top) ──
        display = new JTextField("0");
        display.setEditable(false);              // user can't type in it directly
        display.setFont(new Font("Arial", Font.BOLD, 32));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setBackground(new Color(0xfffdfc));
        display.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        display.setPreferredSize(new Dimension(320, 80));

        // ── Button labels in order (4 columns, 5 rows) ──
        String[] buttonLabels = {
                "C",  "±",  "%",  "÷",
                "7",  "8",  "9",  "×",
                "4",  "5",  "6",  "−",
                "1",  "2",  "3",  "+",
                "0",  ".",  "←",  "="
        };

        // ── Button grid panel ──
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(5, 4, 6, 6)); // 5 rows, 4 cols, 6px gaps
        buttonPanel.setBackground(new Color(0x0f353d));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create each button and add it to the panel
        for (String label : buttonLabels) {
            JButton button = createButton(label);
            buttonPanel.add(button);
        }

        // ── Add everything to the window ──
        setLayout(new BorderLayout());
        add(display,      BorderLayout.NORTH);
        add(buttonPanel,  BorderLayout.CENTER);

        setVisible(true);
    }

    // ─────────────────────────────────────────────
    // createButton — builds one styled button
    // ─────────────────────────────────────────────
    private JButton createButton(String label) {
        JButton btn = new RoundedButton(label, 9);
        btn.setFont(new Font("Arial", Font.BOLD, 18));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Color-code buttons by type
        if (label.equals("=")) {
            btn.setBackground(new Color(0xb04933));
            btn.setForeground(Color.WHITE);
        } else if (label.matches("[÷×−+]")) {
            btn.setBackground(new Color(0xf28f3b));
            btn.setForeground(Color.WHITE);
        } else if (label.matches("[C±%]")) {
            btn.setBackground(new Color(0xffd5c2));
            btn.setForeground(new Color(0x2c3e50));
        } else if (label.matches("←")) {
            btn.setBackground(new Color(0x26e0dd));
            btn.setForeground(new Color(0x2c3e50));
        } else {
            btn.setBackground(new Color(0xfffdfc));
            btn.setForeground(new Color(44, 62, 80));
        }

        btn.addActionListener(this); // tell the button to call actionPerformed()
        return btn;
    }

    // ─────────────────────────────────────────────
    // actionPerformed — called every time a button is clicked
    // This is the HEART of the calculator logic.
    // ─────────────────────────────────────────────
    @Override
    public void actionPerformed(ActionEvent e) {

        String pressed = e.getActionCommand(); // which button was clicked?

        // ── Case 1: A digit (0-9) was pressed ──
        if (pressed.matches("[0-9]")) {
            if (startNewInput) {
                display.setText(pressed);   // replace display with new digit
                startNewInput = false;
            } else {
                if (display.getText().equals("0")) {
                    display.setText(pressed); // don't show "07", just "7"
                } else {
                    display.setText(display.getText() + pressed); // append digit
                }
            }

            // ── Case 2: Decimal point ──
        } else if (pressed.equals(".")) {
            if (startNewInput) {
                display.setText("0.");
                startNewInput = false;
            } else if (!display.getText().contains(".")) {
                // Only add a dot if there isn't one already
                display.setText(display.getText() + ".");
            }

            // ── Case 3: An operator (+, −, ×, ÷) ──
        } else if (pressed.matches("[+−×÷]")) {
            firstNumber = Double.parseDouble(display.getText());
            operator    = pressed;
            startNewInput = true; // next digit starts fresh

            // ── Case 4: Equals ──
        } else if (pressed.equals("=")) {
            secondNumber = Double.parseDouble(display.getText());
            double result = calculate(firstNumber, secondNumber, operator);
            display.setText(formatResult(result));
            operator      = "";
            startNewInput = true;

            // ── Case 5: Clear (C) ──
        } else if (pressed.equals("C")) {
            display.setText("0");
            firstNumber   = 0;
            operator      = "";
            startNewInput = true;

            // ── Case 6: Backspace (⌫) ──
        } else if (pressed.equals("←")) {
            String current = display.getText();
            if (current.length() > 1) {
                display.setText(current.substring(0, current.length() - 1));
            } else {
                display.setText("0");
            }

            // ── Case 7: Toggle sign (±) ──
        } else if (pressed.equals("±")) {
            double val = Double.parseDouble(display.getText());
            display.setText(formatResult(-val));

            // ── Case 8: Percentage (%) ──
        } else if (pressed.equals("%")) {
            double val = Double.parseDouble(display.getText());
            display.setText(formatResult(val / 100));
            startNewInput = true;
        }
    }

    // ─────────────────────────────────────────────
    // calculate — does the actual math
    // ─────────────────────────────────────────────
    private double calculate(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "−": return a - b;
            case "×": return a * b;
            case "÷":
                if (b == 0) {
                    display.setText("Error"); // can't divide by zero
                    startNewInput = true;
                    return 0;
                }
                return a / b;
            default: return b;
        }
    }

    // ─────────────────────────────────────────────
    // formatResult — cleans up the number for display
    // e.g. shows "3" instead of "3.0"
    // ─────────────────────────────────────────────
    private String formatResult(double value) {
        if (value == (long) value) {
            return String.valueOf((long) value); // no decimal if whole number
        } else {
            return String.valueOf(value);
        }
    }

    class RoundedButton extends JButton {

        private int radius;

        public RoundedButton(String text, int radius) {
            super(text);
            this.radius = radius;

            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(getBackground());

            g2.fillRoundRect(
                    0, 0,
                    getWidth(),
                    getHeight(),
                    radius, radius
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }

    // ─────────────────────────────────────────────
    // main — entry point, launches the calculator
    // ─────────────────────────────────────────────
    public static void main(String[] args) {
        // Always create Swing windows on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> new SimpleCalculator());
    }
}