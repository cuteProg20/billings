package com.samwel.srlis.core.utils;


import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Part;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;
import jakarta.activation.DataHandler;

// Java IO / NIO
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

// Java Util
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

// Java Concurrency
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Java Logging
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * EmailNotificationUtils — a self-contained, production-ready email utility.
 *
 * Features:
 *   - Plain-text and HTML email
 *   - CC / BCC support
 *   - File and byte[] attachments
 *   - Inline (CID) image embedding
 *   - Template substitution ({{key}} → value)
 *   - Retry with exponential back-off
 *   - Async send via CompletableFuture
 *   - Builder-style EmailMessage for clean call sites
 *
 * Dependency (pom.xml):
 *   <dependency>
 *     <groupId>com.sun.mail</groupId>
 *     <artifactId>jakarta.mail</artifactId>
 *     <version>2.0.1</version>
 *   </dependency>
 */
public class EmailNotificationUtils {

    private static final Logger LOG = Logger.getLogger(EmailNotificationUtils.class.getName());

    // =========================================================================
    // EmailConfig
    // =========================================================================

    /**
     * Immutable SMTP configuration. Construct via {@link EmailConfig#builder}.
     */
    public static class EmailConfig {

        public final String  host;
        public final int     port;
        public final String  username;
        public final String  password;
        public final String  defaultFrom;
        public final boolean useTls;
        public final boolean useSsl;
        public final int     connectionTimeoutMs;
        public final int     maxRetries;

        private EmailConfig(Builder b) {
            this.host                = b.host;
            this.port                = b.port;
            this.username            = b.username;
            this.password            = b.password;
            this.defaultFrom         = b.defaultFrom;
            this.useTls              = b.useTls;
            this.useSsl              = b.useSsl;
            this.connectionTimeoutMs = b.connectionTimeoutMs;
            this.maxRetries          = b.maxRetries;
        }

        public static Builder builder(String host, int port,
                                      String username, String password) {
            return new Builder(host, port, username, password);
        }

        public static class Builder {
            private final String host;
            private final int    port;
            private final String username;
            private final String password;
            private String  defaultFrom         = "";
            private boolean useTls              = true;
            private boolean useSsl              = false;
            private int     connectionTimeoutMs = 5_000;
            private int     maxRetries          = 3;

            private Builder(String host, int port, String username, String password) {
                this.host     = Objects.requireNonNull(host,     "host");
                this.port     = port;
                this.username = Objects.requireNonNull(username, "username");
                this.password = Objects.requireNonNull(password, "password");
            }

            /** Sender address used when {@link EmailMessage} has no explicit from. */
            public Builder defaultFrom(String from)  { this.defaultFrom         = from; return this; }
            public Builder useTls(boolean v)         { this.useTls              = v;    return this; }
            public Builder useSsl(boolean v)         { this.useSsl              = v;    return this; }
            public Builder connectionTimeout(int ms) { this.connectionTimeoutMs = ms;   return this; }
            public Builder maxRetries(int n)         { this.maxRetries          = n;    return this; }
            public EmailConfig build()               { return new EmailConfig(this); }
        }
    }

    // =========================================================================
    // EmailAttachment
    // =========================================================================

    /**
     * Represents a file attachment or an inline (CID) image.
     *
     * <p>Inline images are embedded in the HTML body and referenced via
     * {@code <img src="cid:contentId">}.</p>
     */
    public static class EmailAttachment {

        public final String name;
        public final byte[] data;
        public final String mimeType;
        /** Non-null when this attachment is an inline CID image. */
        public final String contentId;

        private EmailAttachment(String name, byte[] data,
                                String mimeType, String contentId) {
            this.name      = name;
            this.data      = data;
            this.mimeType  = mimeType;
            this.contentId = contentId;
        }

        /** Create from a {@link File} on disk. MIME type is probed automatically. */
        public static EmailAttachment of(File file) throws IOException {
            String mime = Files.probeContentType(file.toPath());
            return new EmailAttachment(
                    file.getName(),
                    Files.readAllBytes(file.toPath()),
                    mime != null ? mime : "application/octet-stream",
                    null
            );
        }

        /** Create from a raw byte array with an explicit MIME type. */
        public static EmailAttachment of(String name, byte[] data, String mimeType) {
            return new EmailAttachment(name, data, mimeType, null);
        }

        /**
         * Create an inline image embedded via Content-ID.
         *
         * <p>Reference in HTML as {@code <img src="cid:contentId">}.</p>
         */
        public static EmailAttachment inline(String name, byte[] data,
                                             String mimeType, String contentId) {
            return new EmailAttachment(name, data, mimeType, contentId);
        }

        public boolean isInline() { return contentId != null; }
    }

    // =========================================================================
    // EmailMessage
    // =========================================================================

    /**
     * Immutable representation of an email. Construct via {@link EmailMessage#builder}.
     */
    public static class EmailMessage {

        public final String                from;
        public final List<String>          to;
        public final List<String>          cc;
        public final List<String>          bcc;
        public final String                subject;
        public final String                plainBody;
        public final String                htmlBody;
        public final List<EmailAttachment> attachments;
        public final Map<String, String>   headers;

        private EmailMessage(Builder b) {
            this.from        = b.from;
            this.to          = Collections.unmodifiableList(b.to);
            this.cc          = Collections.unmodifiableList(b.cc);
            this.bcc         = Collections.unmodifiableList(b.bcc);
            this.subject     = b.subject;
            this.plainBody   = b.plainBody;
            this.htmlBody    = b.htmlBody;
            this.attachments = Collections.unmodifiableList(b.attachments);
            this.headers     = Collections.unmodifiableMap(b.headers);
        }

        public static Builder builder(String to, String subject) {
            return new Builder(to, subject);
        }

        public static class Builder {
            private String                   from        = null;
            private final List<String>       to          = new ArrayList<>();
            private final List<String>       cc          = new ArrayList<>();
            private final List<String>       bcc         = new ArrayList<>();
            private final String             subject;
            private String                   plainBody   = null;
            private String                   htmlBody    = null;
            private final List<EmailAttachment>  attachments = new ArrayList<>();
            private final Map<String, String>    headers     = new LinkedHashMap<>();

            private Builder(String to, String subject) {
                this.to.add(Objects.requireNonNull(to, "to"));
                this.subject = Objects.requireNonNull(subject, "subject");
            }

            public Builder from(String from)                 { this.from = from;                  return this; }
            public Builder to(String... addrs)               { to.addAll(Arrays.asList(addrs));   return this; }
            public Builder cc(String... addrs)               { cc.addAll(Arrays.asList(addrs));   return this; }
            public Builder bcc(String... addrs)              { bcc.addAll(Arrays.asList(addrs));  return this; }
            public Builder plainBody(String text)            { this.plainBody = text;             return this; }
            public Builder htmlBody(String html)             { this.htmlBody  = html;             return this; }
            public Builder attach(EmailAttachment a)         { attachments.add(a);                return this; }
            public Builder header(String name, String value) { headers.put(name, value);          return this; }

            /**
             * Substitute {@code {{key}}} placeholders in the plain body and HTML body
             * using the provided map.
             */
            public Builder template(Map<String, String> vars) {
                vars.forEach((k, v) -> {
                    String tag = "{{" + k + "}}";
                    if (plainBody != null) plainBody = plainBody.replace(tag, v);
                    if (htmlBody  != null) htmlBody  = htmlBody.replace(tag, v);
                });
                return this;
            }

            public EmailMessage build() {
                if (plainBody == null && htmlBody == null)
                    throw new IllegalStateException(
                            "At least one of plainBody or htmlBody is required");
                return new EmailMessage(this);
            }
        }
    }

    // =========================================================================
    // EmailException
    // =========================================================================

    /** Unchecked exception thrown when all send retries are exhausted. */
    public static class EmailException extends RuntimeException {
        public EmailException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    // =========================================================================
    // Core — fields & constructor
    // =========================================================================

    private final EmailConfig     config;
    private final ExecutorService executor;

    public EmailNotificationUtils(EmailConfig config) {
        this.config   = Objects.requireNonNull(config);
        this.executor = Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r, "email-sender");
            t.setDaemon(true);
            return t;
        });
    }

    // =========================================================================
    // Internal helpers
    // =========================================================================

    /** Build a Jakarta Mail {@link Session} from {@link #config}. */
    private Session buildSession() {
        Properties props = new Properties();
        props.put("mail.smtp.host",              config.host);
        props.put("mail.smtp.port",              String.valueOf(config.port));
        props.put("mail.smtp.auth",              "true");
        props.put("mail.smtp.connectiontimeout", String.valueOf(config.connectionTimeoutMs));
        props.put("mail.smtp.timeout",           String.valueOf(config.connectionTimeoutMs));

        if (config.useSsl) {
            props.put("mail.smtp.ssl.enable",    "true");
            props.put("mail.transport.protocol", "smtps");
        }
        if (config.useTls) {
            props.put("mail.smtp.starttls.enable",   "true");
            props.put("mail.smtp.starttls.required", "true");
        }

        return Session.getInstance(props, new jakarta.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(config.username, config.password);
            }
        });
    }

    /** Compose a {@link MimeMessage} from an {@link EmailMessage}. */
    private MimeMessage compose(Session session, EmailMessage msg)
            throws MessagingException {

        String from = (msg.from != null && !msg.from.isBlank())
                ? msg.from : config.defaultFrom;

        MimeMessage mime = new MimeMessage(session);
        mime.setFrom(new InternetAddress(from));
        mime.setSubject(msg.subject, "UTF-8");
        mime.setSentDate(new Date());

        for (String a : msg.to)  mime.addRecipient(Message.RecipientType.TO,  new InternetAddress(a));
        for (String a : msg.cc)  mime.addRecipient(Message.RecipientType.CC,  new InternetAddress(a));
        for (String a : msg.bcc) mime.addRecipient(Message.RecipientType.BCC, new InternetAddress(a));
        for (var e : msg.headers.entrySet()) mime.setHeader(e.getKey(), e.getValue());

        MimeMultipart root = new MimeMultipart("mixed");

        if (msg.htmlBody != null) {
            // multipart/related wraps the HTML part + any inline images
            MimeMultipart related = new MimeMultipart("related");
            MimeBodyPart  altPart = new MimeBodyPart();
            MimeMultipart alt     = new MimeMultipart("alternative");

            if (msg.plainBody != null) {
                MimeBodyPart plain = new MimeBodyPart();
                plain.setText(msg.plainBody, "UTF-8", "plain");
                alt.addBodyPart(plain);
            }
            MimeBodyPart htmlPart = new MimeBodyPart();
            htmlPart.setText(msg.htmlBody, "UTF-8", "html");
            alt.addBodyPart(htmlPart);

            altPart.setContent(alt);
            related.addBodyPart(altPart);

            for (EmailAttachment a : msg.attachments) {
                if (a.isInline()) related.addBodyPart(toBodyPart(a));
            }

            MimeBodyPart relPart = new MimeBodyPart();
            relPart.setContent(related);
            root.addBodyPart(relPart);
        } else {
            MimeBodyPart plain = new MimeBodyPart();
            plain.setText(msg.plainBody, "UTF-8", "plain");
            root.addBodyPart(plain);
        }

        for (EmailAttachment a : msg.attachments) {
            if (!a.isInline()) root.addBodyPart(toBodyPart(a));
        }

        mime.setContent(root);
        return mime;
    }

    private MimeBodyPart toBodyPart(EmailAttachment a) throws MessagingException {
        MimeBodyPart part = new MimeBodyPart();
        part.setDataHandler(new DataHandler(
                new ByteArrayDataSource(a.data, a.mimeType)));
        part.setFileName(a.name);
        if (a.isInline()) {
            part.setDisposition(Part.INLINE);
            part.setContentID("<" + a.contentId + ">");
        } else {
            part.setDisposition(Part.ATTACHMENT);
        }
        return part;
    }

    // =========================================================================
    // Public send API
    // =========================================================================

    /**
     * Send synchronously with retry and exponential back-off.
     *
     * @param msg the email to send
     * @throws EmailException if all retries are exhausted
     */
    public void send(EmailMessage msg) {
        Session   session = buildSession();
        Exception last    = null;

        for (int attempt = 1; attempt <= config.maxRetries; attempt++) {
            try {
                Transport.send(compose(session, msg));
                LOG.info(() -> "Email sent → " + msg.to + " | " + msg.subject);
                return;
            } catch (MessagingException e) {
                last = e;
                long delayMs = (long) Math.pow(2, attempt) * 500L; // 1 s, 2 s, 4 s …
                LOG.log(Level.WARNING,
                        "Send attempt " + attempt + "/" + config.maxRetries
                                + " failed; retrying in " + delayMs + "ms", e);
                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new EmailException("Interrupted during retry", ie);
                }
            }
        }
        throw new EmailException(
                "All " + config.maxRetries + " send attempts failed", last);
    }

    /**
     * Send asynchronously.
     *
     * @return future that completes normally on success,
     *         or with {@link EmailException} on failure
     */
    public CompletableFuture<Void> sendAsync(EmailMessage msg) {
        return CompletableFuture.runAsync(() -> send(msg), executor);
    }

    /**
     * Send a batch of emails concurrently, one future per message.
     *
     * @return combined future that completes when all messages are sent
     */
    public CompletableFuture<Void> sendBatch(List<EmailMessage> messages) {
        CompletableFuture<?>[] futures = messages.stream()
                .map(this::sendAsync)
                .toArray(CompletableFuture[]::new);
        return CompletableFuture.allOf(futures);
    }

    /** Shut down the async executor gracefully. */
    public void shutdown() {
        executor.shutdown();
    }

    // =========================================================================
    // Static convenience helpers
    // =========================================================================

    /**
     * Send a single plain-text email without managing an instance.
     *
     * @param config  SMTP configuration
     * @param to      recipient address
     * @param subject email subject
     * @param body    plain-text body
     */
    public static void quickSend(EmailConfig config,
                                 String to, String subject, String body) {
        EmailNotificationUtils util = new EmailNotificationUtils(config);
        try {
            util.send(EmailMessage.builder(to, subject).plainBody(body).build());
        } finally {
            util.shutdown();
        }
    }

    /**
     * Build a styled HTML alert email with a red left-border callout box.
     *
     * @param to      recipient address
     * @param subject email subject
     * @param heading bold heading displayed inside the callout
     * @param details body text below the heading
     * @return ready-to-send {@link EmailMessage}
     */
    public static EmailMessage buildAlertEmail(String to, String subject,
                                               String heading, String details) {
        String html = """
            <html><body style="font-family:sans-serif;color:#333">
            <div style="border-left:4px solid #e53e3e;padding:12px 20px;background:#fff5f5">
              <h2 style="margin:0 0 8px;color:#c53030">%s</h2>
              <p style="margin:0">%s</p>
            </div>
            </body></html>
            """.formatted(heading, details);

        return EmailMessage.builder(to, subject)
                .plainBody(heading + "\n\n" + details)
                .htmlBody(html)
                .build();
    }

    /**
     * Replace all {@code {{key}}} placeholders in a string.
     *
     * @param template string containing placeholders
     * @param vars     key → replacement map
     * @return resolved string
     */
    public static String applyTemplate(String template, Map<String, String> vars) {
        String result = template;
        for (Map.Entry<String, String> e : vars.entrySet())
            result = result.replace("{{" + e.getKey() + "}}", e.getValue());
        return result;
    }

    // =========================================================================
    // Usage example
    // =========================================================================

    public void trySendEmail() throws Exception {

        // 1. Configure SMTP
        EmailConfig config = EmailConfig
                .builder("smtp.gmail.com", 587, "you@example.com", "app-password")
                .defaultFrom("You <you@example.com>")
                .useTls(true)
                .maxRetries(3)
                .build();

        EmailNotificationUtils mailer = new EmailNotificationUtils(config);

        // 2. Plain-text email
        mailer.send(
                EmailMessage.builder("alice@example.com", "Hello!")
                        .plainBody("This is a plain-text test.")
                        .build()
        );

        // 3. HTML email with CC and BCC
        mailer.send(
                EmailMessage.builder("bob@example.com", "Styled notification")
                        .cc("manager@example.com")
                        .bcc("audit@example.com")
                        .plainBody("Fallback plain text.")
                        .htmlBody("<h1>Hello Bob</h1><p>This is <b>styled</b>!</p>")
                        .build()
        );

        // 4. File attachment
        mailer.send(
                EmailMessage.builder("carol@example.com", "Your invoice")
                        .htmlBody("<p>Invoice attached.</p>")
                        .attach(EmailAttachment.of(new File("invoice.pdf")))
                        .build()
        );

        // 5. Inline image embedded via CID
        byte[] logoBytes = Files.readAllBytes(new File("logo.png").toPath());
        mailer.send(
                EmailMessage.builder("dave@example.com", "Branded email")
                        .htmlBody("<p><img src='cid:logo'></p><p>Hello Dave!</p>")
                        .attach(EmailAttachment.inline("logo.png", logoBytes, "image/png", "logo"))
                        .build()
        );

        // 6. Template substitution
        String html = """
            <html><body>
            <p>Hi {{name}}, order <b>{{orderId}}</b> shipped on {{date}}.</p>
            </body></html>
            """;
        Map<String, String> vars = Map.of(
                "name",    "Eve",
                "orderId", "ORD-9021",
                "date",    "2026-03-15"
        );
        mailer.send(
                EmailMessage.builder("eve@example.com", "Your order shipped!")
                        .htmlBody(applyTemplate(html, vars))
                        .plainBody(applyTemplate(
                                "Hi {{name}}, order {{orderId}} shipped on {{date}}.", vars))
                        .build()
        );

        // 7. Alert helper
        mailer.send(buildAlertEmail(
                "ops@example.com",
                "[ALERT] Disk usage critical",
                "Disk usage critical",
                "Server prod-01 is at 94% disk capacity."
        ));

        // 8. Async send
        mailer.sendAsync(
                        EmailMessage.builder("frank@example.com", "Async test")
                                .plainBody("Sent asynchronously.")
                                .build()
                ).thenRun(() -> System.out.println("Done"))
                .exceptionally(ex -> { LOG.warning(ex.getMessage()); return null; });

        // 9. Batch send
        mailer.sendBatch(List.of(
                EmailMessage.builder("a@example.com", "Batch 1").plainBody("msg 1").build(),
                EmailMessage.builder("b@example.com", "Batch 2").plainBody("msg 2").build(),
                EmailMessage.builder("c@example.com", "Batch 3").plainBody("msg 3").build()
        )).join();

        mailer.shutdown();
    }
}
