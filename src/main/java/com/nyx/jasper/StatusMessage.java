package com.nyx.jasper;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Status message model representing the module health status
 */
public class StatusMessage {
    
    private String error;
    private String type;
    private String eventtype;
    private String module;
    private String version;
    private int alive;
    private int errors;
    private int internalerrors;
    private int heartbeaterrors;
    private int messages;
    private Map<String, Integer> received;
    private Map<String, Integer> sent;
    private int reportsGenerated;
    private int reportsFailed;
    private Map<String, Integer> reportsByTemplate;
    private long lastReportDurationMs;
    private String lastReportTemplate;
    private String amqclientversion;
    private double starttimets;
    private String starttime;
    private int connections;
    private String icon;

    public StatusMessage() {
        this.received = new HashMap<>();
        this.sent = new HashMap<>();
        this.reportsByTemplate = new ConcurrentHashMap<>();
        this.icon = "calendar";
    }

    // Getters and Setters
    
    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getEventtype() {
        return eventtype;
    }

    public void setEventtype(String eventtype) {
        this.eventtype = eventtype;
    }

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public int getAlive() {
        return alive;
    }

    public void setAlive(int alive) {
        this.alive = alive;
    }

    public int getErrors() {
        return errors;
    }

    public void setErrors(int errors) {
        this.errors = errors;
    }

    public int getInternalerrors() {
        return internalerrors;
    }

    public void setInternalerrors(int internalerrors) {
        this.internalerrors = internalerrors;
    }

    public int getHeartbeaterrors() {
        return heartbeaterrors;
    }

    public void setHeartbeaterrors(int heartbeaterrors) {
        this.heartbeaterrors = heartbeaterrors;
    }

    public int getMessages() {
        return messages;
    }

    public void setMessages(int messages) {
        this.messages = messages;
    }

    public Map<String, Integer> getReceived() {
        return received;
    }

    public void setReceived(Map<String, Integer> received) {
        this.received = received;
    }

    public Map<String, Integer> getSent() {
        return sent;
    }

    public void setSent(Map<String, Integer> sent) {
        this.sent = sent;
    }

    public int getReportsGenerated() {
        return reportsGenerated;
    }

    public void setReportsGenerated(int reportsGenerated) {
        this.reportsGenerated = reportsGenerated;
    }

    public int getReportsFailed() {
        return reportsFailed;
    }

    public void setReportsFailed(int reportsFailed) {
        this.reportsFailed = reportsFailed;
    }

    public Map<String, Integer> getReportsByTemplate() {
        return reportsByTemplate;
    }

    public void setReportsByTemplate(Map<String, Integer> reportsByTemplate) {
        this.reportsByTemplate = reportsByTemplate != null ? reportsByTemplate : new ConcurrentHashMap<>();
    }

    public long getLastReportDurationMs() {
        return lastReportDurationMs;
    }

    public void setLastReportDurationMs(long lastReportDurationMs) {
        this.lastReportDurationMs = lastReportDurationMs;
    }

    public String getLastReportTemplate() {
        return lastReportTemplate;
    }

    public void setLastReportTemplate(String lastReportTemplate) {
        this.lastReportTemplate = lastReportTemplate;
    }

    public String getAmqclientversion() {
        return amqclientversion;
    }

    public void setAmqclientversion(String amqclientversion) {
        this.amqclientversion = amqclientversion;
    }

    public double getStarttimets() {
        return starttimets;
    }

    public void setStarttimets(double starttimets) {
        this.starttimets = starttimets;
    }

    public String getStarttime() {
        return starttime;
    }

    public void setStarttime(String starttime) {
        this.starttime = starttime;
    }

    public int getConnections() {
        return connections;
    }

    public void setConnections(int connections) {
        this.connections = connections;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    /**
     * Increment the sent counter for a specific topic
     */
    public void incrementSent(String topic) {
        sent.merge(topic, 1, Integer::sum);
    }

    /**
     * Increment the received counter for a specific topic/queue
     */
    public void incrementReceived(String destination) {
        received.merge(destination, 1, Integer::sum);
    }

    /**
     * Increment the messages counter
     */
    public void incrementMessages() {
        this.messages++;
    }

    /**
     * Record a successful report generation, its duration and template.
     */
    public synchronized void recordReportGenerated(String template, long durationMs) {
        this.reportsGenerated++;
        this.reportsByTemplate.merge(templateStatsKey(template), 1, Integer::sum);
        this.lastReportTemplate = templateKey(template);
        this.lastReportDurationMs = Math.max(0L, durationMs);
    }

    /**
     * Record a failed report generation attempt.
     */
    public synchronized void recordReportFailed(String template) {
        this.reportsFailed++;
        this.lastReportTemplate = templateKey(template);
    }

    private static String templateKey(String template) {
        if (template == null) {
            return "unknown";
        }
        String trimmed = template.trim();
        return trimmed.isEmpty() ? "unknown" : trimmed;
    }

    /**
     * Build a safe Elasticsearch field name from a template path: dots and
     * slashes in dynamic keys make the bulk indexing of the life sign fail.
     */
    private static String templateStatsKey(String template) {
        String key = templateKey(template);
        if ("unknown".equals(key)) {
            return key;
        }
        while (key.startsWith("./")) {
            key = key.substring(2);
        }
        key = key.replaceAll("[^A-Za-z0-9_-]+", "_").replaceAll("^_+|_+$", "");
        return key.isEmpty() ? "unknown" : key;
    }
}
