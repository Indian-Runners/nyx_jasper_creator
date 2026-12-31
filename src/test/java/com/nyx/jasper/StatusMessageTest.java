package com.nyx.jasper;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * The status published on `NYX_MODULE_INFO`: what the console reads to draw a module tile.
 *
 * The two maps are the traffic counters — one per queue listened to, one per topic published to —
 * and they are keyed by destination name, so the console can show where a module is busy.
 */
public class StatusMessageTest {

    @Test
    public void everyFieldSurvivesItsSetter() {
        StatusMessage status = new StatusMessage();

        status.setError("none");
        status.setType("status");
        status.setEventtype("heartbeat");
        status.setModule("NYX_Jasper_Creator");
        status.setVersion("1.0.22");
        status.setAlive(1);
        status.setErrors(2);
        status.setInternalerrors(3);
        status.setHeartbeaterrors(4);
        status.setMessages(5);
        status.setAmqclientversion("5.18.3");
        status.setStarttimets(1_700_000_000.5);
        status.setStarttime("2026-11-10 20:00:00");
        status.setConnections(6);
        status.setIcon("report");
        status.setReportsGenerated(7);
        status.setReportsFailed(8);
        status.setLastReportDurationMs(1234L);
        status.setLastReportTemplate("/templates/report.jrxml");
        java.util.Map<String, Integer> reportsByTemplate = new java.util.HashMap<>();
        reportsByTemplate.put("/templates/report.jrxml", 7);
        status.setReportsByTemplate(reportsByTemplate);

        assertEquals("none", status.getError());
        assertEquals("status", status.getType());
        assertEquals("heartbeat", status.getEventtype());
        assertEquals("NYX_Jasper_Creator", status.getModule());
        assertEquals("1.0.22", status.getVersion());
        assertEquals(1, status.getAlive());
        assertEquals(2, status.getErrors());
        assertEquals(3, status.getInternalerrors());
        assertEquals(4, status.getHeartbeaterrors());
        assertEquals(5, status.getMessages());
        assertEquals("5.18.3", status.getAmqclientversion());
        assertEquals(1_700_000_000.5, status.getStarttimets(), 0.0001);
        assertEquals("2026-11-10 20:00:00", status.getStarttime());
        assertEquals(6, status.getConnections());
        assertEquals("report", status.getIcon());
        assertEquals(7, status.getReportsGenerated());
        assertEquals(8, status.getReportsFailed());
        assertEquals(1234L, status.getLastReportDurationMs());
        assertEquals("/templates/report.jrxml", status.getLastReportTemplate());
        assertEquals(7, status.getReportsByTemplate().get("/templates/report.jrxml").intValue());
    }

    @Test
    public void aNewStatusIsEmptyButForItsIcon() {
        StatusMessage status = new StatusMessage();

        assertTrue(status.getReceived().isEmpty());
        assertTrue(status.getSent().isEmpty());
        assertTrue(status.getReportsByTemplate().isEmpty());
        assertEquals(0, status.getReportsGenerated());
        assertEquals(0, status.getReportsFailed());
        assertEquals(0L, status.getLastReportDurationMs());
        assertEquals("calendar", status.getIcon());
    }

    @Test
    public void theCountersAccumulatePerDestination() {
        StatusMessage status = new StatusMessage();

        status.incrementReceived("/queue/nyx.jasper.queue");
        status.incrementReceived("/queue/nyx.jasper.queue");
        status.incrementReceived("/queue/JASPER_UPLOAD");
        status.incrementSent("NYX_MODULE_INFO");
        status.incrementMessages();
        status.incrementMessages();

        assertEquals(2, status.getReceived().get("/queue/nyx.jasper.queue").intValue());
        assertEquals(1, status.getReceived().get("/queue/JASPER_UPLOAD").intValue());
        assertEquals(1, status.getSent().get("NYX_MODULE_INFO").intValue());
        assertEquals(2, status.getMessages());
        assertEquals(2, status.getReceived().size());
    }

    @Test
    public void reportStatisticsAccumulateByTemplate() {
        StatusMessage status = new StatusMessage();

        status.recordReportGenerated("/templates/a.jrxml", 42L);
        status.recordReportGenerated("/templates/a.jrxml", 10L);
        status.recordReportGenerated("/templates/b.jrxml", -5L);
        status.recordReportFailed(null);
        status.recordReportFailed("   ");

        assertEquals(3, status.getReportsGenerated());
        assertEquals(2, status.getReportsFailed());
        assertEquals(2, status.getReportsByTemplate().get("templates_a_jrxml").intValue());
        assertEquals(1, status.getReportsByTemplate().get("templates_b_jrxml").intValue());
        assertEquals("unknown", status.getLastReportTemplate());
        assertEquals(0L, status.getLastReportDurationMs());
    }

    @Test
    public void aFailedReportKeepsTheLastSuccessfulDuration() {
        StatusMessage status = new StatusMessage();

        status.recordReportGenerated("a.jrxml", 55L);
        status.recordReportFailed("b.jrxml");

        assertEquals(1, status.getReportsGenerated());
        assertEquals(1, status.getReportsFailed());
        assertEquals(55L, status.getLastReportDurationMs());
        assertEquals("b.jrxml", status.getLastReportTemplate());
        assertEquals(1, status.getReportsByTemplate().get("a_jrxml").intValue());
    }

    @Test
    public void templatePathsBecomeSafeStatusKeys() {
        StatusMessage status = new StatusMessage();

        status.recordReportGenerated("./jasperdef/airport_flight_baggage.jrxml", 10L);
        status.recordReportGenerated("./jasperdef/airport_last_200_messages.jrxml", 10L);

        assertEquals(1, status.getReportsByTemplate().get("jasperdef_airport_flight_baggage_jrxml").intValue());
        assertEquals(1, status.getReportsByTemplate().get("jasperdef_airport_last_200_messages_jrxml").intValue());
        assertEquals("./jasperdef/airport_last_200_messages.jrxml", status.getLastReportTemplate());
    }

    @Test
    public void theMapsCanBeReplaced() {
        StatusMessage status = new StatusMessage();
        java.util.Map<String, Integer> received = new java.util.HashMap<>();
        java.util.Map<String, Integer> sent = new java.util.HashMap<>();

        status.setReceived(received);
        status.setSent(sent);
        status.setReportsByTemplate(null);

        assertSame(received, status.getReceived());
        assertSame(sent, status.getSent());
        assertTrue(status.getReportsByTemplate().isEmpty());
    }

    @Test
    public void aParameterItemKeepsWhatTheEditorSends() {
        ParameterItem item = new ParameterItem();
        item.setName("range");
        item.setTitle("Période");
        item.setType("interval");
        item.setValue("2026-10-09");

        assertEquals("range", item.getName());
        assertEquals("Période", item.getTitle());
        assertEquals("interval", item.getType());
        assertEquals("2026-10-09", item.getValue());
        assertTrue(item.toString().contains("interval"));
        assertTrue(item.toString().contains("Période"));
    }
}
