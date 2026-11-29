package grp7.grp7_os;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Window for the LOOK disk scheduling algorithm.
 * Hand-coded Swing (no .form file), so there is no Design tab for this one.
 * Flow mirrors PNP_GUI: read inputs -> validate -> LOOK_Scheduler.calculate()
 * -> copy public result fields into tables -> draw the head movement graph.
 */

/**
 * Algorithm: Look 
 * Made By Arwhil Antonio Estorninos
 */

public class LOOK_GUI extends JFrame {

    // placeholders: TODO replace with the group's values
    private final JTextField requestsField = new JTextField("98, 183, 37, 122, 14, 124, 65, 67", 30);
    private final JTextField headField = new JTextField("53", 6);
    private final JComboBox<String> directionBox =
            new JComboBox<>(new String[]{"Up (toward higher cylinders)", "Down (toward lower cylinders)"});

    private final JTable orderTable = new JTable(
            new DefaultTableModel(new Object[]{"Step", "Cylinder", "Seek Distance"}, 0));
    private final JTable summaryTable = new JTable(
            new DefaultTableModel(new Object[]{"Total Head Movement", "Average Seek Distance"}, 0));
    private final HeadPathPanel pathPanel = new HeadPathPanel();

    public LOOK_GUI() {
        setTitle("LOOK Disk Scheduling");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        // ---- inputs ----
        JPanel inputPanel = new JPanel(new GridLayout(0, 1, 4, 4));
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Requests (comma-separated):"));
        row1.add(requestsField);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("Head start:"));
        row2.add(headField);
        row2.add(new JLabel("Direction:"));
        row2.add(directionBox);
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton calcBtn = new JButton("Calculate");
        JButton clearBtn = new JButton("Clear");
        calcBtn.addActionListener(e -> calculate());
        clearBtn.addActionListener(e -> clearAll());
        row3.add(calcBtn);
        row3.add(clearBtn);
        inputPanel.add(row1);
        inputPanel.add(row2);
        inputPanel.add(row3);

        // ---- outputs ----
        // the graph gets most of the vertical space (weights 0.25 / 0.10 / 0.65)
        JPanel outputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.fill = GridBagConstraints.BOTH;
        gc.weightx = 1.0;
        gc.insets = new Insets(2, 0, 2, 0);
        gc.gridy = 0;
        gc.weighty = 0.25;
        outputPanel.add(titled(new JScrollPane(orderTable), "Service Order"), gc);
        gc.gridy = 1;
        gc.weighty = 0.10;
        outputPanel.add(titled(new JScrollPane(summaryTable), "Summary"), gc);
        gc.gridy = 2;
        gc.weighty = 0.65;
        outputPanel.add(titled(new JScrollPane(pathPanel), "Head Movement Graph"), gc);

        setLayout(new BorderLayout(6, 6));
        add(inputPanel, BorderLayout.NORTH);
        add(outputPanel, BorderLayout.CENTER);
        setSize(780, 780);
        setLocationRelativeTo(null);
    }

    private JComponent titled(JComponent c, String title) {
        c.setBorder(BorderFactory.createTitledBorder(title));
        return c;
    }

    private void calculate() {
        int[] requests;
        int head;
        try {
            String text = requestsField.getText().trim();
            if (text.isEmpty()) {
                throw new IllegalArgumentException("Enter at least one request.");
            }
            String[] parts = text.split("\\s*,\\s*");
            requests = new int[parts.length];
            for (int i = 0; i < parts.length; i++) {
                requests[i] = Integer.parseInt(parts[i].trim());
                if (requests[i] < 0) {
                    throw new IllegalArgumentException("Cylinder numbers cannot be negative.");
                }
            }
            head = Integer.parseInt(headField.getText().trim());
            if (head < 0) {
                throw new IllegalArgumentException("Head start cannot be negative.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Use whole numbers only (requests separated by commas).",
                    "Invalid input", JOptionPane.ERROR_MESSAGE);
            return;
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean movingUp = directionBox.getSelectedIndex() == 0;

        LOOK_Scheduler sched = new LOOK_Scheduler();
        sched.calculate(requests, head, movingUp);

        // service order table
        DefaultTableModel orderModel = (DefaultTableModel) orderTable.getModel();
        orderModel.setRowCount(0);
        for (int i = 0; i < sched.serviceOrder.size(); i++) {
            orderModel.addRow(new Object[]{i + 1, sched.serviceOrder.get(i), sched.seekDistances.get(i)});
        }

        // summary table
        DefaultTableModel sumModel = (DefaultTableModel) summaryTable.getModel();
        sumModel.setRowCount(0);
        sumModel.addRow(new Object[]{sched.totalHeadMovement, String.format("%.2f", sched.avgSeekDistance)});

        pathPanel.setPath(head, sched.serviceOrder);
    }

    private void clearAll() {
        requestsField.setText("");
        headField.setText("");
        directionBox.setSelectedIndex(0);
        ((DefaultTableModel) orderTable.getModel()).setRowCount(0);
        ((DefaultTableModel) summaryTable.getModel()).setRowCount(0);
        pathPanel.setPath(0, new ArrayList<>());
    }

    /**
     * Draws the head's path like a textbook disk-scheduling figure:
     * cylinder number runs left to right, time (step) runs top to bottom.
     * Step 0 is the starting head position.
     */
    private static class HeadPathPanel extends JPanel {
        private ArrayList<Integer> path = new ArrayList<>();

        HeadPathPanel() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(500, 180));
        }

        void setPath(int head, ArrayList<Integer> order) {
            path = new ArrayList<>();
            if (!order.isEmpty()) {
                path.add(head);
                path.addAll(order);
            }
            setPreferredSize(new Dimension(500, Math.max(180, 28 * path.size() + 70)));
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (path.isEmpty()) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int left = 40, right = 40, top = 40, bottom = 20;
            int w = getWidth() - left - right;
            int h = getHeight() - top - bottom;
            int min = Collections.min(path);
            int max = Collections.max(path);

            // top axis with the lowest and highest cylinder reached
            g2.setColor(Color.GRAY);
            g2.drawLine(left, top - 12, left + w, top - 12);
            g2.setColor(Color.BLACK);
            g2.drawString(String.valueOf(min), xFor(min, min, max, left, w) - 6, top - 18);
            if (max != min) {
                g2.drawString(String.valueOf(max), xFor(max, min, max, left, w) - 6, top - 18);
            }

            // horizontal gridline for every step
            g2.setColor(new Color(220, 220, 220));
            g2.setStroke(new BasicStroke(1f));
            for (int i = 0; i < path.size(); i++) {
                int y = yFor(i, h, top);
                g2.drawLine(left - 10, y, left + w + 10, y);
            }

            // lines between consecutive positions
            g2.setColor(new Color(40, 90, 200));
            g2.setStroke(new BasicStroke(2f));
            for (int i = 0; i < path.size() - 1; i++) {
                g2.drawLine(xFor(path.get(i), min, max, left, w), yFor(i, h, top),
                            xFor(path.get(i + 1), min, max, left, w), yFor(i + 1, h, top));
            }

            // points, cylinder labels, and step numbers
            for (int i = 0; i < path.size(); i++) {
                int x = xFor(path.get(i), min, max, left, w);
                int y = yFor(i, h, top);
                g2.setColor(i == 0 ? new Color(30, 150, 60) : new Color(40, 90, 200));
                g2.fillOval(x - 4, y - 4, 8, 8);
                g2.setColor(Color.BLACK);
                g2.drawString(String.valueOf(path.get(i)), x + 7, y - 5);
                g2.drawString(String.valueOf(i), 8, y + 4);
            }
            g2.dispose();
        }

        private int xFor(int cyl, int min, int max, int left, int w) {
            if (max == min) return left + w / 2;
            return left + (int) ((long) (cyl - min) * w / (max - min));
        }

        private int yFor(int step, int h, int top) {
            if (path.size() <= 1) return top;
            return top + step * h / (path.size() - 1);
        }
    }

    // Run this file directly to test the window without going through MainMenu.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LOOK_GUI().setVisible(true));
    }
}