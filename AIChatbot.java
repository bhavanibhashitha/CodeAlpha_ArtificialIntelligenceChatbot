import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * TASK 3: Artificial Intelligence Chatbot
 * - NLP pipeline: lower-casing, tokenisation, stop-word removal, light stemming
 * - "Trained" on a FAQ knowledge base: TF-IDF vectors + cosine similarity (a classic ML text-matching model)
 * - Rule-based extras: remembers your name, tells time/date
 * - Swing GUI (auto-falls back to console if no display, or use the --console flag)
 *
 * Compile: javac AIChatbot.java
 * Run GUI    : java AIChatbot
 * Run console: java AIChatbot --console
 */
public class AIChatbot {

    // ================================================================ NLP utilities
    static class NLP {
        private static final Set<String> STOP = new HashSet<>(Arrays.asList(
                "a", "an", "the", "is", "are", "am", "was", "were", "be", "to", "of", "and", "or", "in", "on", "at",
                "for", "with", "do", "does", "did", "you", "your", "me", "my", "i", "it", "this", "that", "can",
                "could", "would", "will", "please", "what", "whats", "how", "there", "any", "so", "if", "about",
                "tell", "us", "we", "our", "have", "has", "get", "want", "need", "know", "like", "u", "r"));

        static String stem(String w) {
            int n = w.length();
            if (n > 4 && w.endsWith("ies"))                                     return w.substring(0, n - 3) + "y";
            if (n > 5 && (w.endsWith("sses") || w.endsWith("ches") || w.endsWith("shes") || w.endsWith("xes")))
                return w.substring(0, n - 2);
            if (n > 5 && w.endsWith("ing"))                                     return w.substring(0, n - 3);
            if (n > 4 && w.endsWith("ed"))                                      return w.substring(0, n - 2);
            if (n > 3 && w.endsWith("s") && !w.endsWith("ss"))                  return w.substring(0, n - 1);
            return w;
        }

        static List<String> tokenize(String text) {
            List<String> out = new ArrayList<>();
            String clean = text.toLowerCase().replaceAll("[^a-z0-9\\s]", " ");
            for (String t : clean.split("\\s+")) {
                if (t.isEmpty() || STOP.contains(t)) continue;
                out.add(stem(t));
            }
            return out;
        }
    }

    // ================================================================ knowledge base
    static class Intent {
        final String tag;
        final List<String> patterns, responses;
        Intent(String tag, String[] patterns, String[] responses) {
            this.tag = tag;
            this.patterns = Arrays.asList(patterns);
            this.responses = Arrays.asList(responses);
        }
    }

    static List<Intent> knowledgeBase() {
        List<Intent> kb = new ArrayList<>();
        kb.add(new Intent("greeting",
                new String[]{"hello", "hi", "hey", "good morning", "good evening", "good afternoon", "greetings", "hi there"},
                new String[]{"Hello! How can I help you today?", "Hi there! Ask me anything about our services.",
                        "Hey! What can I do for you?"}));
        kb.add(new Intent("name",
                new String[]{"what is your name", "who are you", "tell me your name", "are you a robot", "are you a bot"},
                new String[]{"I'm JavaBot, a chatbot written in Java.", "I am JavaBot - your virtual assistant."}));
        kb.add(new Intent("howareyou",
                new String[]{"how are you", "how are you doing", "how is it going", "how do you feel"},
                new String[]{"I'm doing great, thanks for asking! How can I help?", "All systems running smoothly!"}));
        kb.add(new Intent("hours",
                new String[]{"what are your opening hours", "when are you open", "working hours", "business timings",
                        "what time do you close", "office hours", "when do you open"},
                new String[]{"We are open Monday to Saturday, 9:00 AM to 6:00 PM. Closed on Sundays."}));
        kb.add(new Intent("contact",
                new String[]{"how can i contact you", "contact details", "phone number", "email address",
                        "customer support number", "how to reach support", "talk to a human"},
                new String[]{"You can reach us at support@example.com or call +91-12345-67890."}));
        kb.add(new Intent("location",
                new String[]{"where are you located", "what is your address", "office location", "where is your office",
                        "how to reach your office"},
                new String[]{"Our head office is at 12 Tech Park Road, Bengaluru, India."}));
        kb.add(new Intent("courses",
                new String[]{"what courses do you offer", "available courses", "list of programs", "which classes are available",
                        "do you teach java", "training programs"},
                new String[]{"We offer Java, Python, Web Development, Data Science and AI/ML courses."}));
        kb.add(new Intent("fees",
                new String[]{"what is the fee", "course fees", "how much does it cost", "price of the course",
                        "what are the charges", "is there any discount"},
                new String[]{"Course fees start at Rs. 4,999. Students get a 20% discount with a valid ID."}));
        kb.add(new Intent("admission",
                new String[]{"how do i register", "how to enroll", "admission process", "how to join", "sign up for a course",
                        "registration steps"},
                new String[]{"Register on our website, choose a course and pay the fee online. You'll get a confirmation email."}));
        kb.add(new Intent("refund",
                new String[]{"refund policy", "can i get my money back", "how to cancel my enrollment", "cancellation policy",
                        "i want a refund"},
                new String[]{"Full refund is available within 7 days of purchase. Contact support to start a refund."}));
        kb.add(new Intent("payment",
                new String[]{"which payment methods do you accept", "can i pay by card", "do you accept upi", "payment options",
                        "how can i pay"},
                new String[]{"We accept credit/debit cards, UPI, net banking and wallets."}));
        kb.add(new Intent("certificate",
                new String[]{"do i get a certificate", "is there any certification", "will i receive a certificate after completion"},
                new String[]{"Yes! A verified completion certificate is provided for every course."}));
        kb.add(new Intent("time",
                new String[]{"what is the time", "current time", "what time is it now", "tell me the time"},
                new String[]{"The current time is {time}."}));
        kb.add(new Intent("date",
                new String[]{"what is the date", "today's date", "what day is it today", "current date"},
                new String[]{"Today is {date}."}));
        kb.add(new Intent("thanks",
                new String[]{"thanks", "thank you", "thanks a lot", "that was helpful", "great thanks"},
                new String[]{"You're welcome!", "Happy to help!", "Anytime! :)"}));
        kb.add(new Intent("bye",
                new String[]{"bye", "goodbye", "see you later", "good night", "exit", "quit"},
                new String[]{"Goodbye! Have a great day!", "Bye! Come back anytime."}));
        return kb;
    }

    // ================================================================ "trained" model: TF-IDF + cosine similarity
    static class ChatEngine {
        private static final double THRESHOLD = 0.30;
        private final List<Intent> intents;
        private final Map<String, Double> idf = new HashMap<>();
        private final List<Map<String, Double>> patternVectors = new ArrayList<>();
        private final List<Intent> patternIntent = new ArrayList<>();
        private final Random rnd = new Random();
        private String userName = null;

        ChatEngine(List<Intent> intents) {
            this.intents = intents;
            train();
        }

        /** Training: compute IDF over every pattern and pre-compute a TF-IDF vector for each one. */
        private void train() {
            List<List<String>> docs = new ArrayList<>();
            for (Intent in : intents)
                for (String p : in.patterns) {
                    docs.add(NLP.tokenize(p));
                    patternIntent.add(in);
                }
            Map<String, Integer> df = new HashMap<>();
            for (List<String> d : docs)
                for (String t : new HashSet<>(d)) df.merge(t, 1, Integer::sum);
            int n = docs.size();
            for (Map.Entry<String, Integer> e : df.entrySet())
                idf.put(e.getKey(), Math.log((n + 1.0) / (e.getValue() + 1.0)) + 1.0);
            for (List<String> d : docs) patternVectors.add(vectorize(d));
        }

        private Map<String, Double> vectorize(List<String> tokens) {
            Map<String, Double> v = new HashMap<>();
            for (String t : tokens) {
                Double w = idf.get(t);
                if (w != null) v.merge(t, w, Double::sum);       // tf * idf
            }
            return v;
        }

        private static double cosine(Map<String, Double> a, Map<String, Double> b) {
            double dot = 0, na = 0, nb = 0;
            for (Map.Entry<String, Double> e : a.entrySet()) {
                na += e.getValue() * e.getValue();
                Double o = b.get(e.getKey());
                if (o != null) dot += e.getValue() * o;
            }
            for (double x : b.values()) nb += x * x;
            return (na == 0 || nb == 0) ? 0 : dot / (Math.sqrt(na) * Math.sqrt(nb));
        }

        boolean isGoodbye(String input) {
            String s = input.toLowerCase().trim();
            return s.equals("bye") || s.equals("quit") || s.equals("exit") || s.equals("goodbye");
        }

        String respond(String input) {
            if (input == null || input.trim().isEmpty()) return "Please type something so I can help you.";

            // rule-based: learn the user's name
            Matcher m = Pattern.compile("(?:my name is|i am called|call me)\\s+([A-Za-z]+)", Pattern.CASE_INSENSITIVE).matcher(input);
            if (m.find()) {
                String n = m.group(1);
                userName = Character.toUpperCase(n.charAt(0)) + n.substring(1).toLowerCase();
                return "Nice to meet you, " + userName + "! How can I help?";
            }
            if (input.toLowerCase().matches(".*\\b(what is|what's|do you know) my name\\b.*"))
                return userName == null ? "You haven't told me your name yet." : "Your name is " + userName + ".";

            // ML-style: best cosine similarity against all trained patterns
            Map<String, Double> q = vectorize(NLP.tokenize(input));
            double best = 0;
            Intent bestIntent = null;
            for (int i = 0; i < patternVectors.size(); i++) {
                double s = cosine(q, patternVectors.get(i));
                if (s > best) { best = s; bestIntent = patternIntent.get(i); }
            }
            if (bestIntent == null || best < THRESHOLD)
                return "Sorry, I didn't understand that. Try asking about courses, fees, timings, refunds or contact details.";

            String reply = bestIntent.responses.get(rnd.nextInt(bestIntent.responses.size()));
            reply = reply.replace("{time}", LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a")))
                         .replace("{date}", LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")));
            if (bestIntent.tag.equals("greeting") && userName != null) reply = "Hello " + userName + "! How can I help you?";
            return reply;
        }
    }

    // ================================================================ GUI
    static void startGui(ChatEngine bot) {
        JFrame frame = new JFrame("JavaBot - AI Chatbot");
        JTextArea chat = new JTextArea();
        chat.setEditable(false);
        chat.setLineWrap(true);
        chat.setWrapStyleWord(true);
        chat.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        JTextField field = new JTextField();
        field.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        JButton send = new JButton("Send");

        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        bottom.add(field, BorderLayout.CENTER);
        bottom.add(send, BorderLayout.EAST);

        frame.setLayout(new BorderLayout(6, 6));
        frame.add(new JScrollPane(chat), BorderLayout.CENTER);
        frame.add(bottom, BorderLayout.SOUTH);
        frame.setSize(520, 620);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        chat.append("JavaBot: Hi! I'm JavaBot. Ask me about courses, fees, timings, refunds...\n\n");

        Runnable submit = () -> {
            String text = field.getText().trim();
            if (text.isEmpty()) return;
            field.setText("");
            chat.append("You: " + text + "\n");
            final boolean bye = bot.isGoodbye(text);
            final String reply = bot.respond(text);
            Timer t = new Timer(350, e -> {                       // small "typing" delay for a real-time feel
                chat.append("JavaBot: " + reply + "\n\n");
                chat.setCaretPosition(chat.getDocument().getLength());
                if (bye) {
                    Timer close = new Timer(900, ev -> System.exit(0));
                    close.setRepeats(false);
                    close.start();
                }
            });
            t.setRepeats(false);
            t.start();
        };
        send.addActionListener(e -> submit.run());
        field.addActionListener(e -> submit.run());

        frame.setVisible(true);
        field.requestFocusInWindow();
    }

    // ================================================================ console
    static void startConsole(ChatEngine bot) {
        System.out.println("JavaBot: Hi! I'm JavaBot. Ask me about courses, fees, timings, refunds... (type 'bye' to quit)");
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.print("You: ");
            if (!sc.hasNextLine()) break;
            String line = sc.nextLine();
            System.out.println("JavaBot: " + bot.respond(line));
            if (bot.isGoodbye(line)) break;
        }
    }

    public static void main(String[] args) {
        ChatEngine bot = new ChatEngine(knowledgeBase());
        boolean console = Arrays.asList(args).contains("--console") || GraphicsEnvironment.isHeadless();
        if (console) startConsole(bot);
        else SwingUtilities.invokeLater(() -> startGui(bot));
    }
}
