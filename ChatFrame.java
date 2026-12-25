
// ChatFrame.java
// The coach chat: a transcript of bubbles (coach on the left, the user on the
// right), a field with a Send button, Enter to send, and a row of suggested
// questions. Every answer comes from CoachBot, which is a rule based engine over
// the same DAOs the screens use - no network call, no model.

import java.awt.*;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.JTextArea;

public class ChatFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final Session session;
    private final CoachBot bot = new CoachBot();
    private final Ui.Column transcript = new Ui.Column();
    private final JTextField input = Ui.field("اكتب سؤالك هنا...");
    private final JScrollPane scroll = Ui.scrollList(transcript);

    public ChatFrame(Session session) {
        this.session = session;

        setTitle("Fitness & Nutrition - Coach");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(980, 740);
        setLocationRelativeTo(null);

        Ui.Shell root = Ui.shell("Coach",
                "Rule based coach: your calories, plans, session and weight from the database",
                Ui.NAV_COACH, session);

        transcript.setBorder(new EmptyBorder(4, 2, 4, 2));
        root.body().add(scroll, BorderLayout.CENTER);
        root.body().add(inputCard(), BorderLayout.SOUTH);

        add(root);
        say("أهلاً يا " + session.getDisplayName() + "، أنا الكوتش بتاعك.\n"
                + "اسألني عن سعراتك، الماكروز، خطتك، تمرين النهاردة أو وزنك. "
                + "ولو محتاج تعرف أنا بعمل ايه اكتب مساعدة.");
    }

    /** Field, Send button and the suggestion chips under the transcript. */
    private JPanel inputCard() {
        JPanel card = Ui.card(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JButton sendButton = Ui.primary("Send");
        sendButton.addActionListener(e -> send());

        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.add(input, BorderLayout.CENTER);
        row.add(sendButton, BorderLayout.EAST);

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chips.setOpaque(false);
        for (String suggestion : CoachBot.suggestions()) {
            JButton chip = Ui.secondary(suggestion);
            chip.setFont(Ui.arabic(java.awt.Font.PLAIN, 12));
            chip.setBorder(new EmptyBorder(6, 12, 6, 12));
            chip.addActionListener(e -> {
                input.setText(suggestion);
                send();
            });
            chips.add(chip);
        }

        input.setFont(Ui.arabic(java.awt.Font.PLAIN, 13));
        input.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        card.add(row, BorderLayout.NORTH);
        card.add(chips, BorderLayout.CENTER);
        input.addActionListener(e -> send());
        return card;
    }

    private void send() {
        String text = input.getText().trim();
        if (text.isEmpty()) {
            return;
        }
        input.setText("");
        addBubble(text, true);
        String answer;
        try {
            answer = bot.reply(session, text);
        } catch (RuntimeException ex) {
            answer = "حصلت مشكلة وأنا بجهز الرد: " + ex.getMessage();
        }
        addBubble(answer, false);
        Exercise exercise = bot.exerciseFor(text);
        if (exercise != null) {
            addImageBubble(exercise.getMediaPath());
        }
        input.requestFocusInWindow();
    }

    /** The first message of the conversation, without sending anything. */
    private void say(String text) {
        addBubble(text, false);
    }

    private void addBubble(String text, boolean fromUser) {
        int maxWidth = 460;
        JTextArea area = new JTextArea(text);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setOpaque(false);
        area.setBorder(null);
        area.setFont(Ui.arabic(java.awt.Font.PLAIN, 13));
        area.setForeground(fromUser ? Color.WHITE : Ui.TEXT);
        area.setComponentOrientation(containsArabic(text)
                ? java.awt.ComponentOrientation.RIGHT_TO_LEFT
                : java.awt.ComponentOrientation.LEFT_TO_RIGHT);
        area.setSize(new Dimension(maxWidth, Short.MAX_VALUE));
        Dimension pref = area.getPreferredSize();
        area.setPreferredSize(new Dimension(Math.min(maxWidth, pref.width), pref.height));

        JPanel bubble = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (fromUser) {
                    g2.setPaint(Ui.gradientDown(getHeight()));
                } else {
                    g2.setColor(Ui.CARD_2);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                if (!fromUser) {
                    g2.setColor(Ui.BORDER);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        bubble.setOpaque(false);
        bubble.setBorder(new EmptyBorder(11, 15, 11, 15));
        bubble.add(area, BorderLayout.CENTER);

        JPanel row = new JPanel(new FlowLayout(fromUser ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.add(bubble);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        transcript.add(row);
        transcript.add(Ui.spacer(8));
        transcript.revalidate();
        transcript.repaint();
        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = scroll.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }

    private void addImageBubble(String path) {
        if (path == null || path.isEmpty()) {
            return;
        }
        java.io.File file = new java.io.File(path);

        if (!file.exists()) {
            return;
        }
        try {
            java.awt.image.BufferedImage image = javax.imageio.ImageIO.read(file);
            if (image == null) {
                return;
            }
            int width = Math.min(460, image.getWidth());
            int height = image.getHeight() * width / image.getWidth();
            java.awt.Image scaled = image.getScaledInstance(width, height, java.awt.Image.SCALE_SMOOTH);
            JLabel picture = new JLabel(new javax.swing.ImageIcon(scaled));

            JPanel bubble = new JPanel(new BorderLayout());
            bubble.setOpaque(false);
            bubble.setBorder(new EmptyBorder(2, 15, 2, 15));
            bubble.add(picture, BorderLayout.CENTER);

            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            row.setOpaque(false);
            row.add(bubble);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);

            transcript.add(row);
            transcript.add(Ui.spacer(8));
            transcript.revalidate();
            transcript.repaint();
        } catch (java.io.IOException ex) {
            // مفيش صورة، الشرح لوحده كفاية
        }
    }

    /** Arabic letters are U+0600..U+06FF, so those bubbles read right to left. */
    private static boolean containsArabic(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '\u0600' && c <= '\u06FF') {
                return true;
            }
        }
        return false;
    }
}
