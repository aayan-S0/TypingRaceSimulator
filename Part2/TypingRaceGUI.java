import java.awt.*;
import java.util.Arrays;
import javax.swing.*;

/**
 * Part 2 — Graphical Typing Race Simulator.
 
 * @author Aayan Saad
 * @version 28/04/2026
 */
public class TypingRaceGUI extends JFrame
{
    // -----------------------------------------------------------------------
    // Passages
    // -----------------------------------------------------------------------
    private static final String[] PASSAGES = {
        "The quick brown fox",
        "The quick brown fox jumps over the lazy dog",
        "How vexingly quick daft zebras jump near the old river bank on a warm summer day"
    };
    private static final int[] PASSAGE_LENGTHS = { 19, 43, 79 };

    // -----------------------------------------------------------------------
    // Typing styles — name + accuracy modifier + burnout modifier + description
    // -----------------------------------------------------------------------
    private static final String[] STYLES = {
        "Touch Typist", "Hunt & Peck", "Phone Thumbs", "Voice-to-Text"
    };
    private static final double[] STYLE_ACC_MOD = { 0.05, -0.10, -0.05, -0.15 };
    private static final double[] STYLE_BO_MOD  = { 0.01, -0.01,  0.00, -0.02 };
    private static final String[] STYLE_DESC = {
        "+5% acc, slight burnout risk",
        "-10% acc, lower burnout risk",
        "-5% acc, neutral burnout",
        "-15% acc, lowest burnout risk"
    };

    // -----------------------------------------------------------------------
    // Keyboard types
    // -----------------------------------------------------------------------
    private static final String[] KEYBOARDS = {
        "Mechanical", "Membrane", "Touchscreen", "Stenography"
    };
    private static final double[] KB_SPEED_MOD   = {  0.05,  0.00, -0.05,  0.10 };
    private static final double[] KB_MISTYPE_MOD = { -0.02,  0.00,  0.05, -0.03 };
    private static final String[] KB_DESC = {
        "+5% speed, -2% mistype",
        "No modifier",
        "-5% speed, +5% mistype",
        "+10% speed, -3% mistype"
    };

    // -----------------------------------------------------------------------
    // Sponsors
    // -----------------------------------------------------------------------
    private static final String[] SPONSOR_NAMES = {
        "KeyCorp", "SwiftType", "NeonKeys", "TurboDesk", "FingerFlex"
    };
    private static final String[] SPONSOR_CONDS = {
        "No burnouts this race (+50 coins)",
        "Finish 1st (+40 coins)",
        "Accuracy above 70% (+30 coins)",
        "Finish in under 60 turns (+35 coins)",
        "Beat your personal best WPM (+25 coins)"
    };

    // -----------------------------------------------------------------------
    // Typist slot colours
    // -----------------------------------------------------------------------
    private static final Color[] SLOT_COLOURS = {
        Color.CYAN, Color.PINK, Color.GREEN,
        Color.YELLOW, new Color(180, 60, 255), Color.ORANGE
    };
    private static final String[] DEFAULT_SYMS  = {"①","②","③","④","⑤","⑥"};
    private static final String[] DEFAULT_NAMES = {
        "TURBOFINGERS","QWERTY_QUEEN","HUNT_N_PECK",
        "SPEEDSTER","KEYMASTER","TYPELORD"
    };

    // -----------------------------------------------------------------------
    // Runtime state
    // -----------------------------------------------------------------------
    private int      seatCount;
    private int      passageLength;
    private String   currentPassage;
    private Typist[] typists;
    private Timer    raceTimer;
    private long     raceStartTime;
    private int      turnCount;
    private int[]    burnoutCounts;
    private int[]    mistypeCounts;
    private int[]    typeCounts;
    private boolean[]burnoutFree;

    // Persistent stats (indexed 0-5)
    private int[]    points       = new int[6];
    private int[]    wins         = new int[6];
    private int[]    consecWins   = new int[6];
    private double[] bestWPM      = new double[6];
    private double[] earnings     = new double[6];
    private int      totalRaces   = 0;

    // -----------------------------------------------------------------------
    // Setup UI components
    // -----------------------------------------------------------------------
    private JSpinner          seatSpinner;
    private JComboBox<String> passageCombo;
    private JTextField        customField;
    private JCheckBox         autocorrectBox, caffeineBox, nightBox;
    private JTextField[]      nameFields   = new JTextField[6];
    private JTextField[]      symFields    = new JTextField[6];
    private JComboBox[]       styleBoxes   = new JComboBox[6];
    private JComboBox[]       kbBoxes      = new JComboBox[6];
    private JSlider[]         accSliders   = new JSlider[6];
    private JLabel[]          accLabels    = new JLabel[6];
    private JLabel[]          styleDescs   = new JLabel[6];
    private JLabel[]          kbDescs      = new JLabel[6];
    private JCheckBox[]       wristBoxes   = new JCheckBox[6];
    private JCheckBox[]       drinkBoxes   = new JCheckBox[6];
    private JCheckBox[]       noiseBoxes   = new JCheckBox[6];
    private JComboBox[]       sponsorBoxes = new JComboBox[6];
    private JPanel            cardsRow;

    // Race UI
    private JLabel[]       laneLabels;
    private JProgressBar[] bars;
    private JLabel[]       statusLabels;
    private JLabel         passageLabel;
    private JPanel         lanesPanel;

    // Results UI
    private JLabel winnerLabel;
    private JPanel statsPanel;

    // Leaderboard UI
    private JTextArea lbArea;
    private JTextArea sponsorArea;

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------
    public TypingRaceGUI()
    {
        setTitle("Typing Race Simulator — ECS414U");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);
        setLayout(new CardLayout());

        add(buildSetupPanel(),       "setup");
        add(buildRacePanel(),        "race");
        add(buildResultsPanel(),     "results");
        add(buildLeaderboardPanel(), "leaderboard");

        showPanel("setup");
        setVisible(true);
    }

    private void showPanel(String name)
    {
        ((CardLayout) getContentPane().getLayout()).show(getContentPane(), name);
    }

    // -----------------------------------------------------------------------
    // SETUP PANEL
    // -----------------------------------------------------------------------
    @SuppressWarnings("unchecked")
    private JScrollPane buildSetupPanel()
    {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));

        // Title
        JLabel title = new JLabel("TYPING RACE SIMULATOR", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        root.add(title, BorderLayout.NORTH);

        // Config bar
        JPanel cfg = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        cfg.setBorder(BorderFactory.createTitledBorder("Race Configuration"));

        cfg.add(new JLabel("Typists (2-6):"));
        seatSpinner = new JSpinner(new SpinnerNumberModel(3, 2, 6, 1));
        seatSpinner.setPreferredSize(new Dimension(55, 26));
        seatSpinner.addChangeListener(e -> rebuildCards((int) seatSpinner.getValue()));
        cfg.add(seatSpinner);

        cfg.add(new JLabel("Passage:"));
        passageCombo = new JComboBox<>(new String[]{
            "Short (19 chars)", "Medium (43 chars)", "Long (79 chars)", "Custom"
        });
        passageCombo.setSelectedIndex(1);
        passageCombo.addActionListener(e ->
            customField.setVisible(passageCombo.getSelectedIndex() == 3));
        cfg.add(passageCombo);

        customField = new JTextField("Enter custom passage", 20);
        customField.setVisible(false);
        cfg.add(customField);

        autocorrectBox = new JCheckBox("Autocorrect (slideBack halved)");
        caffeineBox    = new JCheckBox("Caffeine Mode (+speed turns 1-10, then +burnout)");
        nightBox       = new JCheckBox("Night Shift (-10% accuracy all)");
        cfg.add(autocorrectBox);
        cfg.add(caffeineBox);
        cfg.add(nightBox);

        // Cards
        cardsRow = new JPanel(new GridLayout(1, 3, 8, 0));
        for (int i = 0; i < 6; i++) initSlot(i);
        populateCards(3);

        JPanel centre = new JPanel(new BorderLayout(0, 8));
        centre.add(cfg,      BorderLayout.NORTH);
        centre.add(cardsRow, BorderLayout.CENTER);
        root.add(centre, BorderLayout.CENTER);

        // Buttons
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        JButton start = new JButton("START RACE");
        start.setFont(new Font("Arial", Font.BOLD, 14));
        start.addActionListener(e -> startRace());

        JButton lb = new JButton("LEADERBOARD");
        lb.addActionListener(e -> { refreshLeaderboard(); showPanel("leaderboard"); });

        btns.add(start);
        btns.add(lb);
        root.add(btns, BorderLayout.SOUTH);

        JScrollPane sc = new JScrollPane(root);
        sc.setBorder(null);
        return sc;
    }

    @SuppressWarnings("unchecked")
    private void initSlot(int i)
    {
        nameFields[i] = new JTextField(DEFAULT_NAMES[i]);
        symFields[i]  = new JTextField(DEFAULT_SYMS[i]);

        int defAcc = i == 0 ? 85 : i == 1 ? 60 : 30;
        accSliders[i] = new JSlider(0, 100, defAcc);
        int idx = i;
        accLabels[i] = new JLabel(defAcc + "%");
        accSliders[i].addChangeListener(e -> accLabels[idx].setText(accSliders[idx].getValue() + "%"));

        styleBoxes[i] = new JComboBox<>(STYLES);
        styleDescs[i] = new JLabel(STYLE_DESC[0]);
        styleDescs[i].setFont(new Font("Arial", Font.ITALIC, 10));
        styleBoxes[i].addActionListener(e ->
            styleDescs[idx].setText(STYLE_DESC[styleBoxes[idx].getSelectedIndex()]));

        kbBoxes[i] = new JComboBox<>(KEYBOARDS);
        kbDescs[i] = new JLabel(KB_DESC[0]);
        kbDescs[i].setFont(new Font("Arial", Font.ITALIC, 10));
        kbBoxes[i].addActionListener(e ->
            kbDescs[idx].setText(KB_DESC[kbBoxes[idx].getSelectedIndex()]));

        wristBoxes[i] = new JCheckBox("Wrist Support (burnout duration -1)");
        drinkBoxes[i] = new JCheckBox("Energy Drink (+10% acc first half, -10% second)");
        noiseBoxes[i] = new JCheckBox("Noise-Cancelling (-1 slideBack amount)");

        String[] spOpts = new String[SPONSOR_NAMES.length + 1];
        spOpts[0] = "No Sponsor";
        for (int j = 0; j < SPONSOR_NAMES.length; j++)
            spOpts[j + 1] = SPONSOR_NAMES[j] + ": " + SPONSOR_CONDS[j];
        sponsorBoxes[i] = new JComboBox<>(spOpts);
    }

    private JPanel makeCard(int i)
    {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(SLOT_COLOURS[i], 2),
            "Typist " + (i + 1)
        ));

        card.add(label("Name:"));          card.add(nameFields[i]);
        card.add(label("Symbol:"));        card.add(symFields[i]);
        card.add(label("Accuracy:"));      card.add(accSliders[i]); card.add(accLabels[i]);
        card.add(label("Typing Style:")); card.add(styleBoxes[i]); card.add(styleDescs[i]);
        card.add(label("Keyboard:"));     card.add(kbBoxes[i]);    card.add(kbDescs[i]);
        card.add(label("Accessories:"));
        card.add(wristBoxes[i]);
        card.add(drinkBoxes[i]);
        card.add(noiseBoxes[i]);
        card.add(label("Sponsor:"));      card.add(sponsorBoxes[i]);

        return card;
    }

    private void populateCards(int count)
    {
        cardsRow.removeAll();
        cardsRow.setLayout(new GridLayout(1, count, 8, 0));
        for (int i = 0; i < count; i++) cardsRow.add(makeCard(i));
        cardsRow.revalidate();
        cardsRow.repaint();
    }

    private void rebuildCards(int count)
    {
        seatCount = count;
        populateCards(count);
    }

    // -----------------------------------------------------------------------
    // RACE PANEL
    // -----------------------------------------------------------------------
    private JPanel buildRacePanel()
    {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));

        JLabel title = new JLabel("RACE IN PROGRESS", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));

        passageLabel = new JLabel("", SwingConstants.CENTER);
        passageLabel.setFont(new Font("Monospaced", Font.ITALIC, 12));

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(title);
        top.add(passageLabel);
        panel.add(top, BorderLayout.NORTH);

        lanesPanel = new JPanel();
        panel.add(lanesPanel, BorderLayout.CENTER);

        return panel;
    }

    private void buildLanes()
    {
        lanesPanel.removeAll();
        lanesPanel.setLayout(new GridLayout(seatCount, 1, 0, 8));

        laneLabels   = new JLabel[seatCount];
        bars         = new JProgressBar[seatCount];
        statusLabels = new JLabel[seatCount];

        for (int i = 0; i < seatCount; i++)
        {
            JPanel lane = new JPanel(new BorderLayout(8, 4));
            lane.setBorder(BorderFactory.createLineBorder(SLOT_COLOURS[i], 2));
            lane.setBackground(new Color(240, 240, 240));

            laneLabels[i] = new JLabel(DEFAULT_SYMS[i] + " " + DEFAULT_NAMES[i]);
            laneLabels[i].setFont(new Font("Arial", Font.BOLD, 13));
            laneLabels[i].setPreferredSize(new Dimension(160, 20));

            bars[i] = new JProgressBar(0, 100);
            bars[i].setStringPainted(true);
            bars[i].setString("0%");
            bars[i].setForeground(SLOT_COLOURS[i]);
            bars[i].setPreferredSize(new Dimension(0, 26));

            statusLabels[i] = new JLabel("Ready", SwingConstants.RIGHT);
            statusLabels[i].setFont(new Font("Arial", Font.PLAIN, 11));
            statusLabels[i].setPreferredSize(new Dimension(200, 20));

            lane.add(laneLabels[i],  BorderLayout.WEST);
            lane.add(bars[i],        BorderLayout.CENTER);
            lane.add(statusLabels[i],BorderLayout.EAST);
            lanesPanel.add(lane);
        }
        lanesPanel.revalidate();
        lanesPanel.repaint();
    }

    // -----------------------------------------------------------------------
    // RESULTS PANEL
    // -----------------------------------------------------------------------
    private JPanel buildResultsPanel()
    {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));

        winnerLabel = new JLabel("", SwingConstants.CENTER);
        winnerLabel.setFont(new Font("Arial", Font.BOLD, 20));
        panel.add(winnerLabel, BorderLayout.NORTH);

        statsPanel = new JPanel(new GridLayout(1, 3, 8, 0));
        panel.add(statsPanel, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        JButton again = new JButton("RACE AGAIN");
        again.addActionListener(e -> showPanel("setup"));
        JButton lb = new JButton("LEADERBOARD");
        lb.addActionListener(e -> { refreshLeaderboard(); showPanel("leaderboard"); });
        btns.add(again);
        btns.add(lb);
        panel.add(btns, BorderLayout.SOUTH);

        return panel;
    }

    // -----------------------------------------------------------------------
    // LEADERBOARD PANEL
    // -----------------------------------------------------------------------
    private JPanel buildLeaderboardPanel()
    {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));

        JLabel title = new JLabel("LEADERBOARD & SPONSOR EARNINGS", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(1, 2, 12, 0));

        lbArea     = new JTextArea();
        lbArea.setEditable(false);
        lbArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        sponsorArea = new JTextArea();
        sponsorArea.setEditable(false);
        sponsorArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JPanel lbPanel = new JPanel(new BorderLayout());
        lbPanel.setBorder(BorderFactory.createTitledBorder("Rankings & Badges"));
        lbPanel.add(new JScrollPane(lbArea), BorderLayout.CENTER);

        JPanel spPanel = new JPanel(new BorderLayout());
        spPanel.setBorder(BorderFactory.createTitledBorder("Sponsor Earnings"));
        spPanel.add(new JScrollPane(sponsorArea), BorderLayout.CENTER);

        content.add(lbPanel);
        content.add(spPanel);
        panel.add(content, BorderLayout.CENTER);

        JButton back = new JButton("BACK TO SETUP");
        back.addActionListener(e -> showPanel("setup"));
        panel.add(back, BorderLayout.SOUTH);

        return panel;
    }

    // -----------------------------------------------------------------------
    // RACE LOGIC
    // -----------------------------------------------------------------------
    @SuppressWarnings("unchecked")
    private void startRace()
    {
        seatCount = (int) seatSpinner.getValue();

        int pIdx = passageCombo.getSelectedIndex();
        if (pIdx == 3)
        {
            currentPassage = customField.getText().trim();
            if (currentPassage.isEmpty()) currentPassage = "The quick brown fox";
            passageLength = currentPassage.length();
        }
        else
        {
            currentPassage = PASSAGES[pIdx];
            passageLength  = PASSAGE_LENGTHS[pIdx];
        }

        typists      = new Typist[seatCount];
        burnoutCounts = new int[seatCount];
        mistypeCounts = new int[seatCount];
        typeCounts    = new int[seatCount];
        burnoutFree   = new boolean[seatCount];
        Arrays.fill(burnoutFree, true);
        turnCount = 0;
        totalRaces++;

        for (int i = 0; i < seatCount; i++)
        {
            String name   = nameFields[i].getText().trim();
            String symStr = symFields[i].getText().trim();
            char   sym    = symStr.isEmpty() ? DEFAULT_SYMS[i].charAt(0) : symStr.charAt(0);

            double acc = accSliders[i].getValue() / 100.0;
            acc += STYLE_ACC_MOD[styleBoxes[i].getSelectedIndex()];
            acc += KB_MISTYPE_MOD[kbBoxes[i].getSelectedIndex()];
            if (nightBox.isSelected()) acc -= 0.10;
            acc = Math.max(0.0, Math.min(1.0, acc));

            typists[i] = new Typist(sym, name, acc);
        }

        buildLanes();
        for (int i = 0; i < seatCount; i++)
        {
            laneLabels[i].setText(symFields[i].getText().trim() + "  " + nameFields[i].getText().trim());
            bars[i].setValue(0);
            bars[i].setString("0%");
            statusLabels[i].setText("Ready");
            bars[i].setForeground(SLOT_COLOURS[i]);
        }

        passageLabel.setText("\"" + currentPassage + "\"");
        showPanel("race");
        raceStartTime = System.currentTimeMillis();
        raceTimer = new Timer(200, e -> runTurn());
        raceTimer.start();
    }

    private void runTurn()
    {
        turnCount++;
        boolean done = false;
        for (int i = 0; i < seatCount; i++)
        {
            advance(i);
            updateLane(i);
            if (typists[i].getProgress() >= passageLength) done = true;
        }
        if (done) endRace();
    }

    @SuppressWarnings("unchecked")
    private void advance(int i)
    {
        Typist t = typists[i];
        if (t.isBurntOut()) { t.recoverFromBurnout(); return; }

        double acc = t.getAccuracy();

        // Caffeine mode boost for first 10 turns
        if (caffeineBox.isSelected() && turnCount <= 10) acc = Math.min(1.0, acc + 0.15);

        // Energy drink
        if (drinkBoxes[i].isSelected())
        {
            double half = (passageLength / 0.5) / 4.0;
            if (turnCount < half) acc = Math.min(1.0, acc + 0.10);
            else acc = Math.max(0.0, acc - 0.10);
        }

        // Type a character
        double speed = Math.min(1.0, acc + KB_SPEED_MOD[kbBoxes[i].getSelectedIndex()]);
        if (Math.random() < speed) { t.typeCharacter(); typeCounts[i]++; }

        // Mistype
        int slide = autocorrectBox.isSelected() ? 1 : 2;
        if (noiseBoxes[i].isSelected()) slide = Math.max(1, slide - 1);
        if (Math.random() < (1.0 - acc) * 0.3) { t.slideBack(slide); mistypeCounts[i]++; }

        // Burnout
        double bo = 0.05 * acc * acc + STYLE_BO_MOD[styleBoxes[i].getSelectedIndex()];
        if (wristBoxes[i].isSelected()) bo *= 0.5;
        if (caffeineBox.isSelected() && turnCount > 10) bo += 0.05;
        bo = Math.max(0, bo);
        if (Math.random() < bo)
        {
            int dur = wristBoxes[i].isSelected() ? 2 : 3;
            t.burnOut(dur);
            t.setAccuracy(Math.max(0, t.getAccuracy() - 0.01));
            burnoutCounts[i]++;
            burnoutFree[i] = false;
        }
    }

    private void updateLane(int i)
    {
        int pct = Math.min(100, (int)((typists[i].getProgress() / (double) passageLength) * 100));
        bars[i].setValue(pct);
        bars[i].setString(pct + "%");
        if (typists[i].isBurntOut())
            statusLabels[i].setText("BURNT OUT (" + typists[i].getBurnoutTurnsRemaining() + " turns)");
        else
            statusLabels[i].setText(String.format("Acc:%.0f%%  Burnouts:%d",
                typists[i].getAccuracy() * 100, burnoutCounts[i]));
    }

    @SuppressWarnings("unchecked")
    private void endRace()
    {
        raceTimer.stop();
        double elapsed = (System.currentTimeMillis() - raceStartTime) / 1000.0;
        double wpm     = (passageLength / 5.0) / (elapsed / 60.0);

        // Determine finish order
        int[] order = new int[seatCount];
        boolean[] counted = new boolean[seatCount];
        for (int place = 0; place < seatCount; place++)
        {
            int best = -1;
            for (int i = 0; i < seatCount; i++)
                if (!counted[i] && (best == -1 ||
                    typists[i].getProgress() > typists[best].getProgress()))
                    best = i;
            order[place] = best;
            counted[best] = true;
        }
        int winnerId = order[0];

        // Update persistent stats
        for (int i = 0; i < seatCount; i++)
        {
            if (wpm > bestWPM[i]) bestWPM[i] = wpm;
            int pos = 0;
            for (int j = 0; j < seatCount; j++) if (order[j] == i) pos = j;
            points[i] += pos == 0 ? 5 : pos == 1 ? 3 : pos == 2 ? 2 : 1;
            if (i == winnerId)
            {
                wins[i]++;
                consecWins[i]++;
                typists[i].setAccuracy(typists[i].getAccuracy() + 0.02);
            }
            else consecWins[i] = 0;

            // Sponsor bonus
            int spIdx = sponsorBoxes[i].getSelectedIndex() - 1;
            double base = pos == 0 ? 100 : pos == 1 ? 70 : pos == 2 ? 50 : 30;
            if (spIdx >= 0)
            {
                double accPct = typeCounts[i] + mistypeCounts[i] > 0
                    ? (typeCounts[i] / (double)(typeCounts[i] + mistypeCounts[i])) * 100 : 100;
                boolean bonus = false;
                switch (spIdx)
                {
                    case 0: bonus = burnoutFree[i]; break;
                    case 1: bonus = (i == winnerId); break;
                    case 2: bonus = (accPct > 70); break;
                    case 3: bonus = (turnCount < 60); break;
                    case 4: bonus = (wpm >= bestWPM[i] * 0.95); break;
                }
                if (bonus) base += spIdx == 0 ? 50 : spIdx == 1 ? 40 : spIdx == 2 ? 30 : spIdx == 3 ? 35 : 25;
            }
            earnings[i] += base;
        }

        // Build stats cards
        statsPanel.removeAll();
        statsPanel.setLayout(new GridLayout(1, seatCount, 8, 0));

        for (int i = 0; i < seatCount; i++)
        {
            int pos = 0;
            for (int j = 0; j < seatCount; j++) if (order[j] == i) pos = j + 1;
            double accPct = typeCounts[i] + mistypeCounts[i] > 0
                ? (typeCounts[i] / (double)(typeCounts[i] + mistypeCounts[i])) * 100 : 100;

            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(SLOT_COLOURS[i], 2),
                pos + ordinal(pos) + " — " + typists[i].getName()
            ));

            card.add(statRow("WPM",            String.format("%.1f", wpm)));
            card.add(statRow("Accuracy %",      String.format("%.1f%%", accPct)));
            card.add(statRow("Burnouts",        burnoutCounts[i] + ""));
            card.add(statRow("Acc change",      String.format("%.0f%% → %.0f%%",
                                 accSliders[i].getValue() * 1.0,
                                 typists[i].getAccuracy() * 100)));
            card.add(statRow("Personal best",   String.format("%.1f WPM", bestWPM[i])));
            card.add(statRow("Total points",    points[i] + ""));
            card.add(statRow("Earnings",        String.format("%.0f coins", earnings[i])));

            statsPanel.add(card);
        }

        winnerLabel.setText("And the winner is... " + typists[winnerId].getName() + "!");
        statsPanel.revalidate();
        statsPanel.repaint();
        showPanel("results");
    }

    private void refreshLeaderboard()
    {
        if (totalRaces == 0)
        {
            lbArea.setText("No races yet.");
            sponsorArea.setText("No races yet.");
            return;
        }

        Integer[] idx = new Integer[seatCount];
        for (int i = 0; i < seatCount; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> points[b] - points[a]);

        StringBuilder lb = new StringBuilder("=== RANKINGS ===\n\n");
        for (int rank = 0; rank < seatCount; rank++)
        {
            int i = idx[rank];
            lb.append(rank + 1).append(". ").append(nameFields[i].getText().trim()).append("\n");
            lb.append("   Points:    ").append(points[i]).append("\n");
            lb.append("   Wins:      ").append(wins[i]).append("\n");
            lb.append("   Best WPM:  ").append(String.format("%.1f", bestWPM[i])).append("\n");
            if (consecWins[i] >= 3) lb.append("   BADGE: Speed Demon (3 consecutive wins)\n");
            if (burnoutFree != null && burnoutCounts != null &&
                burnoutCounts.length > i && burnoutCounts[i] == 0)
                lb.append("   BADGE: Iron Fingers (no burnouts)\n");
            lb.append("\n");
        }
        lbArea.setText(lb.toString());

        Arrays.sort(idx, (a, b) -> (int)(earnings[b] - earnings[a]));
        StringBuilder sp = new StringBuilder("=== SPONSOR EARNINGS ===\n\n");
        for (int rank = 0; rank < seatCount; rank++)
        {
            int i = idx[rank];
            int sIdx = sponsorBoxes[i].getSelectedIndex();
            sp.append(rank + 1).append(". ").append(nameFields[i].getText().trim()).append("\n");
            sp.append("   Sponsor:  ").append(sIdx == 0 ? "None" : SPONSOR_NAMES[sIdx - 1]).append("\n");
            sp.append("   Earnings: ").append(String.format("%.0f coins", earnings[i])).append("\n\n");
        }
        sponsorArea.setText(sp.toString());
    }

    // Entry point required by spec
    public void startRaceGUI() { setVisible(true); }

    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(TypingRaceGUI::new);
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------
    private JLabel label(String t)
    {
        JLabel l = new JLabel(t);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JPanel statRow(String label, String value)
    {
        JPanel row = new JPanel(new BorderLayout());
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        row.add(new JLabel(label + ":"), BorderLayout.WEST);
        JLabel v = new JLabel(value, SwingConstants.RIGHT);
        v.setFont(new Font("Arial", Font.BOLD, 11));
        row.add(v, BorderLayout.EAST);
        return row;
    }

    private String ordinal(int n)
    {
        if (n == 1) return "st";
        if (n == 2) return "nd";
        if (n == 3) return "rd";
        return "th";
    }
}