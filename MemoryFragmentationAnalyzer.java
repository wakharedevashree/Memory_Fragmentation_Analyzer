import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

class Block {
    int start, size;
    boolean isFree;
    String process;
    int requested;

    Block(int start, int size) {
        this.start = start;
        this.size = size;
        this.isFree = true;
        this.process = null;
        this.requested = 0;
    }

    int getInternalFragmentation() {
        if (!isFree) {
            return size - requested;
        }
        return 0;
    }

    @Override
    public String toString() {
        if (isFree) {
            return String.format("FREE  | %3d KB | %3d - %3d", size, start, start + size);
        } else {
            int internalFrag = size - requested;
            return String.format("%-5s | %3d/%3d KB | %3d - %3d | Internal: %d KB",
                    process, requested, size, start, start + size, internalFrag);
        }
    }
}

class MemoryManager {
    List<Block> blocks = new ArrayList<>();
    int total;
    String lastAlgorithm = "First Fit";

    MemoryManager(int total) {
        this.total = total;
        blocks.add(new Block(0, total));
    }

    void reset() {
        blocks.clear();
        blocks.add(new Block(0, total));
    }

    boolean allocate(String name, int size, String algo) {
        this.lastAlgorithm = algo;
        Block chosen = null;
        int chosenIndex = -1;

        for (int i = 0; i < blocks.size(); i++) {
            Block b = blocks.get(i);
            if (b.isFree && b.size >= size) {
                if (algo.equals("First Fit")) {
                    chosen = b;
                    chosenIndex = i;
                    break;
                }
                if (algo.equals("Best Fit")) {
                    if (chosen == null || b.size < chosen.size) {
                        chosen = b;
                        chosenIndex = i;
                    }
                }
                if (algo.equals("Worst Fit")) {
                    if (chosen == null || b.size > chosen.size) {
                        chosen = b;
                        chosenIndex = i;
                    }
                }
            }
        }

        if (chosen == null)
            return false;

        if (chosen.size > size) {
            Block remaining = new Block(chosen.start + size, chosen.size - size);
            remaining.isFree = true;
            blocks.add(chosenIndex + 1, remaining);
            chosen.size = size;
        }

        chosen.isFree = false;
        chosen.process = name;
        chosen.requested = size;

        blocks.sort(Comparator.comparingInt(b -> b.start));
        return true;
    }

    void deallocate(String name) {
        for (Block b : blocks) {
            if (!b.isFree && b.process.equals(name)) {
                b.isFree = true;
                b.process = null;
                b.requested = 0;
            }
        }
        merge();
    }

    void merge() {
        blocks.sort(Comparator.comparingInt(b -> b.start));
        for (int i = 0; i < blocks.size() - 1; i++) {
            Block a = blocks.get(i);
            Block b = blocks.get(i + 1);
            if (a.isFree && b.isFree) {
                a.size += b.size;
                blocks.remove(i + 1);
                i--;
            }
        }
    }

    int getUsed() {
        int u = 0;
        for (Block b : blocks)
            if (!b.isFree)
                u += b.requested;
        return u;
    }

    int getInternalFrag() {
        int f = 0;
        for (Block b : blocks) {
            if (!b.isFree) {
                f += (b.size - b.requested);
            }
        }
        return f;
    }

    int getExternalFrag() {
        int totalFree = 0;
        int largestFree = 0;

        for (Block b : blocks) {
            if (b.isFree) {
                totalFree += b.size;
                if (b.size > largestFree) {
                    largestFree = b.size;
                }
            }
        }
        return totalFree - largestFree;
    }

    int getLargestFreeBlock() {
        int largestFree = 0;
        for (Block b : blocks) {
            if (b.isFree && b.size > largestFree) {
                largestFree = b.size;
            }
        }
        return largestFree;
    }

    int getFreeBlockCount() {
        int count = 0;
        for (Block b : blocks) {
            if (b.isFree) {
                count++;
            }
        }
        return count;
    }

    double getInternalFragPercentage() {
        int totalUsed = getUsed();
        if (totalUsed == 0)
            return 0;
        return (getInternalFrag() * 100.0) / totalUsed;
    }

    double getExternalFragPercentage() {
        int totalFree = getFree();
        if (totalFree == 0)
            return 0;
        return (getExternalFrag() * 100.0) / totalFree;
    }

    int getFree() {
        int f = 0;
        for (Block b : blocks)
            if (b.isFree)
                f += b.size;
        return f;
    }

    List<Block> getBlocks() {
        return blocks;
    }

    String getLastAlgorithm() {
        return lastAlgorithm;
    }
}

class MemoryVisualizer extends JPanel {
    private List<Block> blocks;
    private int totalMemory;

    public MemoryVisualizer() {
        setPreferredSize(new Dimension(800, 150));
        setBackground(new Color(248, 249, 250));
        setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(52, 73, 94), 2),
                "Memory Visualization",
                TitledBorder.CENTER,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14),
                new Color(52, 73, 94)));
    }

    public void updateMemory(List<Block> blocks, int total) {
        this.blocks = blocks;
        this.totalMemory = total;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (blocks == null || blocks.isEmpty())
            return;

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth() - 40;
        int height = 80;
        int x = 20;
        int y = 35;

        // Draw legend
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2d.setColor(new Color(144, 238, 144));
        g2d.fillRect(20, 10, 15, 10);
        g2d.setColor(Color.BLACK);
        g2d.drawString("FREE", 40, 19);

        g2d.setColor(new Color(255, 99, 132));
        g2d.fillRect(100, 10, 15, 10);
        g2d.setColor(Color.BLACK);
        g2d.drawString("USED", 120, 19);

        g2d.setColor(new Color(255, 200, 100));
        g2d.fillRect(180, 10, 15, 10);
        g2d.setColor(Color.BLACK);
        g2d.drawString("INTERNAL FRAGMENTATION", 200, 19);

        for (Block block : blocks) {
            int blockWidth = (int) ((double) block.size / totalMemory * width);

            if (block.isFree) {
                GradientPaint gradient = new GradientPaint(x, y, new Color(144, 238, 144),
                        x, y + height, new Color(100, 200, 100));
                g2d.setPaint(gradient);
                g2d.fillRect(x, y, blockWidth, height);
                g2d.setColor(new Color(46, 204, 113));
                g2d.drawRect(x, y, blockWidth, height);
            } else {
                int internalFrag = block.size - block.requested;
                int usedWidth = (int) ((double) block.requested / block.size * blockWidth);

                GradientPaint usedGradient = new GradientPaint(x, y, new Color(255, 99, 132),
                        x, y + height, new Color(231, 76, 60));
                g2d.setPaint(usedGradient);
                g2d.fillRect(x, y, usedWidth, height);

                if (internalFrag > 0) {
                    GradientPaint fragGradient = new GradientPaint(x + usedWidth, y, new Color(255, 200, 100),
                            x + usedWidth, y + height, new Color(241, 196, 15));
                    g2d.setPaint(fragGradient);
                    g2d.fillRect(x + usedWidth, y, blockWidth - usedWidth, height);
                }

                g2d.setColor(new Color(192, 57, 43));
                g2d.drawRect(x, y, blockWidth, height);
            }

            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 11));
            String text;
            if (block.isFree) {
                text = "FREE: " + block.size + "KB";
            } else {
                text = block.process + ": " + block.requested + "/" + block.size + "KB";
            }

            FontMetrics fm = g2d.getFontMetrics();
            int textWidth = fm.stringWidth(text);
            if (textWidth < blockWidth - 10) {
                g2d.drawString(text, x + (blockWidth - textWidth) / 2, y + height / 2 + 5);
            } else {
                g2d.drawString(block.size + "KB", x + (blockWidth - fm.stringWidth(block.size + "KB")) / 2,
                        y + height / 2 + 5);
            }

            x += blockWidth;
        }

        g2d.setColor(Color.GRAY);
        g2d.setFont(new Font("Monospaced", Font.PLAIN, 9));
        g2d.drawString("0", 15, y + height + 15);
        g2d.drawString(totalMemory + "KB", getWidth() - 35, y + height + 15);
    }
}

class FragmentationMeter extends JPanel {
    private double internalPercent;
    private double externalPercent;

    public FragmentationMeter() {
        setPreferredSize(new Dimension(200, 90));
        setBackground(Color.WHITE);
    }

    public void updateMetrics(double internal, double external) {
        this.internalPercent = internal;
        this.externalPercent = external;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth() - 20;
        int barHeight = 22;
        int x = 10;
        int y = 20;

        // Internal Fragmentation Bar
        g2d.setColor(new Color(236, 240, 241));
        g2d.fillRoundRect(x, y, width, barHeight, 10, 10);

        int internalWidth = (int) (width * internalPercent / 100);
        if (internalWidth > 0) {
            g2d.setColor(new Color(241, 196, 15));
            g2d.fillRoundRect(x, y, internalWidth, barHeight, 10, 10);
        }

        g2d.setColor(new Color(52, 73, 94));
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2d.drawString("INTERNAL: " + String.format("%.1f%%", internalPercent), x + 10, y - 3);

        // External Fragmentation Bar
        y += barHeight + 15;
        g2d.setColor(new Color(236, 240, 241));
        g2d.fillRoundRect(x, y, width, barHeight, 10, 10);

        int externalWidth = (int) (width * externalPercent / 100);
        if (externalWidth > 0) {
            g2d.setColor(new Color(231, 76, 60));
            g2d.fillRoundRect(x, y, externalWidth, barHeight, 10, 10);
        }

        g2d.drawString("EXTERNAL: " + String.format("%.1f%%", externalPercent), x + 10, y - 3);
    }
}

public class MemoryFragmentationAnalyzer extends JFrame {
    private MemoryManager manager = new MemoryManager(1024);
    private JTextArea memoryArea;
    private JTextField nameField, sizeField;
    private JComboBox<String> algoBox;
    private JLabel utilValue, freeValue, internalValue, externalValue;
    private JLabel internalPercentValue, externalPercentValue, freeBlocksValue, largestFreeValue;
    private JLabel processCountValue, algorithmStatus, fragStatus;
    private JProgressBar memoryBar;
    private MemoryVisualizer visualizer;
    private JTextArea analysisArea;
    private FragmentationMeter fragMeter;
    private JPanel internalDetailsPanel;

    private final Color PRIMARY = new Color(52, 73, 94);
    private final Color SECONDARY = new Color(41, 128, 185);
    private final Color SUCCESS = new Color(46, 204, 113);
    private final Color DANGER = new Color(231, 76, 60);
    private final Color WARNING = new Color(241, 196, 15);
    private final Color BG_COLOR = new Color(236, 240, 241);

    public MemoryFragmentationAnalyzer() {
        setTitle("Memory Fragmentation Analyzer");
        setSize(1300, 850);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }

        initComponents();
        update();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_COLOR);

        add(createHeader(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
        add(createControlPanel(), BorderLayout.SOUTH);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("MEMORY FRAGMENTATION ANALYZER", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("First Fit | Best Fit | Worst Fit - Dynamic Memory Allocation", JLabel.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(255, 255, 255, 200));

        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setOpaque(false);
        textPanel.add(title, BorderLayout.CENTER);
        textPanel.add(subtitle, BorderLayout.SOUTH);
        header.add(textPanel, BorderLayout.CENTER);

        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        infoPanel.setOpaque(false);

        algorithmStatus = new JLabel("Algorithm: First Fit");
        algorithmStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        algorithmStatus.setForeground(Color.WHITE);

        fragStatus = new JLabel("Status: Optimal");
        fragStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        fragStatus.setForeground(Color.WHITE);

        infoPanel.add(algorithmStatus);
        infoPanel.add(fragStatus);
        header.add(infoPanel, BorderLayout.NORTH);

        memoryBar = new JProgressBar(0, 100);
        memoryBar.setStringPainted(true);
        memoryBar.setForeground(SUCCESS);
        memoryBar.setBackground(new Color(255, 255, 255, 100));
        memoryBar.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.add(memoryBar, BorderLayout.SOUTH);

        return header;
    }

    private JPanel createMainPanel() {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(BG_COLOR);
        main.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        visualizer = new MemoryVisualizer();
        main.add(visualizer, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.55);

        memoryArea = new JTextArea();
        memoryArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        memoryArea.setBackground(new Color(44, 62, 80));
        memoryArea.setForeground(new Color(46, 204, 113));
        memoryArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(memoryArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(SECONDARY, 1),
                "Memory Allocation Table",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                SECONDARY));

        analysisArea = new JTextArea(7, 40);
        analysisArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        analysisArea.setBackground(new Color(255, 250, 240));
        analysisArea.setForeground(Color.BLACK);
        analysisArea.setEditable(false);
        JScrollPane alertScroll = new JScrollPane(analysisArea);
        alertScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(WARNING, 1),
                "Fragmentation Analysis Report",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                WARNING));

        splitPane.setTopComponent(scrollPane);
        splitPane.setBottomComponent(alertScroll);
        main.add(splitPane, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(BG_COLOR);
        rightPanel.setPreferredSize(new Dimension(320, 0));
        rightPanel.add(createStatsPanel(), BorderLayout.CENTER);
        rightPanel.add(createInternalDetailsPanel(), BorderLayout.SOUTH);
        main.add(rightPanel, BorderLayout.EAST);

        return main;
    }

    private JPanel createInternalDetailsPanel() {
        internalDetailsPanel = new JPanel();
        internalDetailsPanel.setLayout(new BoxLayout(internalDetailsPanel, BoxLayout.Y_AXIS));
        internalDetailsPanel.setBackground(Color.WHITE);
        internalDetailsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SECONDARY, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel title = new JLabel("INTERNAL FRAGMENTATION");
        title.setFont(new Font("Segoe UI", Font.BOLD, 12));
        title.setForeground(PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        internalDetailsPanel.add(title);
        internalDetailsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        return internalDetailsPanel;
    }

    private void updateInternalDetails() {
        internalDetailsPanel.removeAll();

        JLabel title = new JLabel("INTERNAL FRAGMENTATION");
        title.setFont(new Font("Segoe UI", Font.BOLD, 12));
        title.setForeground(PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        internalDetailsPanel.add(title);
        internalDetailsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        boolean hasFrag = false;
        for (Block block : manager.getBlocks()) {
            if (!block.isFree && block.getInternalFragmentation() > 0) {
                hasFrag = true;
                JPanel row = new JPanel(new BorderLayout(8, 0));
                row.setBackground(new Color(255, 248, 225));
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(WARNING, 1),
                        BorderFactory.createEmptyBorder(6, 8, 6, 8)));

                JLabel name = new JLabel(block.process);
                name.setFont(new Font("Segoe UI", Font.BOLD, 11));

                int wasted = block.getInternalFragmentation();
                double pct = (wasted * 100.0 / block.size);
                JLabel waste = new JLabel(String.format("Wasted: %d KB (%.1f%%)", wasted, pct));
                waste.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                waste.setForeground(DANGER);

                row.add(name, BorderLayout.WEST);
                row.add(waste, BorderLayout.EAST);

                internalDetailsPanel.add(row);
                internalDetailsPanel.add(Box.createRigidArea(new Dimension(0, 4)));
            }
        }

        if (!hasFrag) {
            JLabel none = new JLabel("No internal fragmentation detected");
            none.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            none.setForeground(SUCCESS);
            none.setAlignmentX(Component.CENTER_ALIGNMENT);
            internalDetailsPanel.add(none);
        }

        internalDetailsPanel.revalidate();
        internalDetailsPanel.repaint();
    }

    private JPanel createStatsPanel() {
        JPanel stats = new JPanel();
        stats.setLayout(new BoxLayout(stats, BoxLayout.Y_AXIS));
        stats.setBackground(BG_COLOR);
        stats.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        stats.add(createStatCard("MEMORY USAGE", "0%", PRIMARY));
        stats.add(Box.createRigidArea(new Dimension(0, 8)));
        stats.add(createStatCard("FREE MEMORY", "0 KB", SUCCESS));
        stats.add(Box.createRigidArea(new Dimension(0, 8)));

        fragMeter = new FragmentationMeter();
        JPanel meterWrap = new JPanel(new BorderLayout());
        meterWrap.setBackground(Color.WHITE);
        meterWrap.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        meterWrap.add(fragMeter, BorderLayout.CENTER);
        stats.add(meterWrap);
        stats.add(Box.createRigidArea(new Dimension(0, 8)));

        stats.add(createStatCard("INTERNAL FRAG", "0 KB", WARNING));
        stats.add(Box.createRigidArea(new Dimension(0, 8)));
        stats.add(createStatCard("EXTERNAL FRAG", "0 KB", DANGER));
        stats.add(Box.createRigidArea(new Dimension(0, 8)));
        stats.add(createStatCard("INT FRAG %", "0%", WARNING));
        stats.add(Box.createRigidArea(new Dimension(0, 8)));
        stats.add(createStatCard("EXT FRAG %", "0%", DANGER));
        stats.add(Box.createRigidArea(new Dimension(0, 8)));
        stats.add(createStatCard("FREE BLOCKS", "0", SECONDARY));
        stats.add(Box.createRigidArea(new Dimension(0, 8)));
        stats.add(createStatCard("LARGEST FREE", "0 KB", new Color(155, 89, 182)));
        stats.add(Box.createRigidArea(new Dimension(0, 8)));
        stats.add(createStatCard("TOTAL MEMORY", "1024 KB", new Color(155, 89, 182)));
        stats.add(Box.createRigidArea(new Dimension(0, 8)));
        stats.add(createStatCard("ACTIVE PROCS", "0", SECONDARY));

        return stats;
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        titleLabel.setForeground(Color.GRAY);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(color);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        if (title.equals("MEMORY USAGE"))
            utilValue = valueLabel;
        else if (title.equals("FREE MEMORY"))
            freeValue = valueLabel;
        else if (title.equals("INTERNAL FRAG"))
            internalValue = valueLabel;
        else if (title.equals("EXTERNAL FRAG"))
            externalValue = valueLabel;
        else if (title.equals("INT FRAG %"))
            internalPercentValue = valueLabel;
        else if (title.equals("EXT FRAG %"))
            externalPercentValue = valueLabel;
        else if (title.equals("FREE BLOCKS"))
            freeBlocksValue = valueLabel;
        else if (title.equals("LARGEST FREE"))
            largestFreeValue = valueLabel;
        else if (title.equals("ACTIVE PROCS"))
            processCountValue = valueLabel;

        return card;
    }

    private JPanel createControlPanel() {
        JPanel control = new JPanel();
        control.setBackground(Color.WHITE);
        control.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)));
        control.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 0));

        nameField = createTextField(10);
        sizeField = createTextField(6);
        algoBox = new JComboBox<>(new String[] { "First Fit", "Best Fit", "Worst Fit" });
        algoBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        algoBox.setBackground(Color.WHITE);
        algoBox.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JButton allocBtn = createButton("ALLOCATE", SUCCESS);
        JButton freeBtn = createButton("FREE", DANGER);
        JButton resetBtn = createButton("RESET", PRIMARY);

        control.add(createFieldPanel("Process:", nameField));
        control.add(createFieldPanel("Size (KB):", sizeField));
        control.add(createFieldPanel("Algorithm:", algoBox));
        control.add(allocBtn);
        control.add(freeBtn);
        control.add(resetBtn);

        allocBtn.addActionListener(e -> allocate());
        freeBtn.addActionListener(e -> free());
        resetBtn.addActionListener(e -> {
            manager.reset();
            update();
            showMessage("Memory reset successfully", SUCCESS);
        });

        return control;
    }

    private JTextField createTextField(int cols) {
        JTextField field = new JTextField(cols);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        return field;
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bg.darker());
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }

    private JPanel createFieldPanel(String label, JComponent comp) {
        JPanel panel = new JPanel(new BorderLayout(6, 0));
        panel.setBackground(Color.WHITE);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        panel.add(lbl, BorderLayout.WEST);
        panel.add(comp, BorderLayout.CENTER);
        return panel;
    }

    private void allocate() {
        try {
            String name = nameField.getText().trim();
            int size = Integer.parseInt(sizeField.getText().trim());
            String algo = (String) algoBox.getSelectedItem();

            if (name.isEmpty()) {
                showMessage("Enter process name", DANGER);
                return;
            }
            if (size <= 0 || size > 1024) {
                showMessage("Size must be 1-1024 KB", DANGER);
                return;
            }

            if (manager.allocate(name, size, algo)) {
                showMessage(name + " allocated (" + size + "KB) using " + algo, SUCCESS);
                update();
            } else {
                showMessage("Allocation failed - insufficient memory", DANGER);
            }
        } catch (NumberFormatException e) {
            showMessage("Invalid size", DANGER);
        }
    }

    private void free() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showMessage("Enter process name to free", DANGER);
            return;
        }
        manager.deallocate(name);
        showMessage(name + " deallocated", WARNING);
        update();
    }

    private void updateAnalysis() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== FRAGMENTATION ANALYSIS ===\n\n");

        int internal = manager.getInternalFrag();
        double internalPct = manager.getInternalFragPercentage();
        int external = manager.getExternalFrag();
        double externalPct = manager.getExternalFragPercentage();

        sb.append("INTERNAL FRAGMENTATION:\n");
        if (internal == 0) {
            sb.append("  [OK] None detected\n");
        } else {
            sb.append(String.format("  Total: %d KB (%.1f%% of used memory)\n", internal, internalPct));
            for (Block b : manager.getBlocks()) {
                if (!b.isFree && b.getInternalFragmentation() > 0) {
                    sb.append(String.format("  - %s: %d KB wasted\n", b.process, b.getInternalFragmentation()));
                }
            }
            if (internalPct > 30)
                sb.append("  [WARNING] High internal fragmentation!\n");
        }

        sb.append("\nEXTERNAL FRAGMENTATION:\n");
        if (external == 0) {
            sb.append("  [OK] None detected\n");
        } else {
            sb.append(String.format("  Total: %d KB (%.1f%% of free memory)\n", external, externalPct));
            sb.append(String.format("  Free blocks: %d\n", manager.getFreeBlockCount()));
            sb.append(String.format("  Largest free: %d KB\n", manager.getLargestFreeBlock()));
            if (externalPct > 50)
                sb.append("  [CRITICAL] Severe external fragmentation!\n");
            else if (externalPct > 30)
                sb.append("  [WARNING] Moderate external fragmentation\n");
        }

        analysisArea.setText(sb.toString());

        if (externalPct > 50 || internalPct > 40) {
            fragStatus.setText("Status: Critical");
            fragStatus.setForeground(DANGER);
            analysisArea.setBackground(new Color(255, 220, 220));
        } else if (externalPct > 30 || internalPct > 20) {
            fragStatus.setText("Status: Warning");
            fragStatus.setForeground(WARNING);
            analysisArea.setBackground(new Color(255, 255, 200));
        } else {
            fragStatus.setText("Status: Optimal");
            fragStatus.setForeground(SUCCESS);
            analysisArea.setBackground(new Color(220, 255, 220));
        }
    }

    private void update() {
        visualizer.updateMemory(manager.getBlocks(), manager.total);

        memoryArea.setText("");
        memoryArea.append("+----------+-------------+--------------+----------------------+\n");
        memoryArea.append("| Process  | Size        | Address      | Internal Frag        |\n");
        memoryArea.append("+----------+-------------+--------------+----------------------+\n");

        for (Block b : manager.getBlocks()) {
            if (b.isFree) {
                memoryArea.append(String.format("| %-8s | %3d KB (free)| %3d - %-3d    | %-20s |\n",
                        "FREE", b.size, b.start, b.start + b.size, "-"));
            } else {
                int frag = b.size - b.requested;
                memoryArea.append(String.format("| %-8s | %3d/%3d KB | %3d - %-3d    | %d KB (%.1f%%)     |\n",
                        b.process, b.requested, b.size, b.start, b.start + b.size,
                        frag, (frag * 100.0 / b.size)));
            }
        }
        memoryArea.append("+----------+-------------+--------------+----------------------+\n");

        int used = manager.getUsed();
        double util = (used * 100.0) / manager.total;

        if (utilValue != null)
            utilValue.setText(String.format("%.1f%%", util));
        if (freeValue != null)
            freeValue.setText(manager.getFree() + " KB");
        if (internalValue != null)
            internalValue.setText(manager.getInternalFrag() + " KB");
        if (externalValue != null)
            externalValue.setText(manager.getExternalFrag() + " KB");
        if (internalPercentValue != null)
            internalPercentValue.setText(String.format("%.1f%%", manager.getInternalFragPercentage()));
        if (externalPercentValue != null)
            externalPercentValue.setText(String.format("%.1f%%", manager.getExternalFragPercentage()));
        if (freeBlocksValue != null)
            freeBlocksValue.setText(String.valueOf(manager.getFreeBlockCount()));
        if (largestFreeValue != null)
            largestFreeValue.setText(manager.getLargestFreeBlock() + " KB");
        if (processCountValue != null) {
            long count = manager.getBlocks().stream().filter(b -> !b.isFree).count();
            processCountValue.setText(String.valueOf(count));
        }

        fragMeter.updateMetrics(manager.getInternalFragPercentage(), manager.getExternalFragPercentage());
        updateInternalDetails();
        updateAnalysis();

        memoryBar.setValue((int) util);
        memoryBar.setString(String.format("Used: %.1f%% (%d / %d KB)", util, used, manager.total));
        memoryBar.setForeground(util > 80 ? DANGER : (util > 60 ? WARNING : SUCCESS));

        algorithmStatus.setText("Algorithm: " + algoBox.getSelectedItem());
    }

    private void showMessage(String msg, Color color) {
        JPanel panel = new JPanel();
        panel.setBackground(color);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        JLabel label = new JLabel(msg);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(Color.WHITE);
        panel.add(label);

        JWindow window = new JWindow();
        window.setBackground(new Color(0, 0, 0, 0));
        window.add(panel);
        window.pack();

        Point loc = getLocation();
        Dimension size = getSize();
        Dimension winSize = window.getSize();
        window.setLocation(loc.x + size.width / 2 - winSize.width / 2, loc.y + size.height - 100);
        window.setVisible(true);

        new Timer().schedule(new TimerTask() {
            public void run() {
                SwingUtilities.invokeLater(window::dispose);
            }
        }, 1500);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MemoryFragmentationAnalyzer().setVisible(true));
    }
}