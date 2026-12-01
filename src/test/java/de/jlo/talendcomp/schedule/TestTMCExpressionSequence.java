package de.jlo.talendcomp.schedule;

import static org.junit.Assert.assertEquals;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.junit.Test;

/**
 * Checks sequences of start times, especially at the boundaries:
 * a time exactly one minute after the start, the last times of a day and weeks containing Sunday.
 */
public class TestTMCExpressionSequence {

	private static final String TIMES = "\"atTimes\":{\"type\":\"AT_SPECIFIC_TIMES\",\"times\":[\"06:00\",\"18:30\"]}";

	private static List<String> sequence(String json, String from, int count) throws Exception {
		SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd HH:mm");
		TMCExpression ex = new TMCExpression(json);
		Date d = f.parse(from);
		List<String> result = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			d = ex.getNextValidTimeAfter(d);
			result.add(f.format(d));
		}
		return result;
	}

	private static String trigger(String type, int interval, String extra) {
		return "{\"type\":\"" + type + "\",\"interval\":" + interval + ",\"startDate\":\"2023-07-18\",\"timeZone\":\"Europe/Berlin\"," + TIMES + extra + "}";
	}

	@Test
	public void testDailyTimeOneMinuteAfterStart() throws Exception {
		assertEquals(Arrays.asList("2026-11-30 06:00", "2026-11-30 18:30", "2026-12-01 06:00", "2026-12-01 18:30"),
				sequence(trigger("DAILY", 1, ""), "2026-11-30 05:59", 4));
	}

	@Test
	public void testDailyInterval2() throws Exception {
		assertEquals(Arrays.asList("2026-11-30 06:00", "2026-11-30 18:30", "2026-12-02 06:00", "2026-12-02 18:30"),
				sequence(trigger("DAILY", 2, ""), "2026-11-30 00:00", 4));
	}

	@Test
	public void testWeeklyAllTimesOfLastDay() throws Exception {
		// 2026-11-30 is a Monday
		assertEquals(Arrays.asList("2026-11-30 06:00", "2026-11-30 18:30", "2026-12-02 06:00", "2026-12-02 18:30", "2026-12-07 06:00"),
				sequence(trigger("WEEKLY", 1, ",\"atDays\":{\"type\":\"DAY_OF_WEEK\",\"days\":[\"MONDAY\",\"WEDNESDAY\"]}"), "2026-11-29 12:00", 5));
	}

	@Test
	public void testWeeklyWithSunday() throws Exception {
		// the week starts with Monday, Sunday is the last day
		assertEquals(Arrays.asList("2026-11-29 18:30", "2026-11-30 06:00", "2026-11-30 18:30", "2026-12-06 06:00", "2026-12-06 18:30", "2026-12-07 06:00"),
				sequence(trigger("WEEKLY", 1, ",\"atDays\":{\"type\":\"DAY_OF_WEEK\",\"days\":[\"SUNDAY\",\"MONDAY\"]}"), "2026-11-29 12:00", 6));
	}

	@Test
	public void testWeeklyInterval2() throws Exception {
		// Wednesday 2026-12-02 after the last time: the next active week starts at 2026-12-14
		assertEquals(Arrays.asList("2026-12-14 06:00", "2026-12-14 18:30", "2026-12-16 06:00"),
				sequence(trigger("WEEKLY", 2, ",\"atDays\":{\"type\":\"DAY_OF_WEEK\",\"days\":[\"MONDAY\",\"WEDNESDAY\"]}"), "2026-12-02 19:00", 3));
	}

	@Test
	public void testMonthlyTimeOneMinuteAfterStart() throws Exception {
		assertEquals(Arrays.asList("2026-11-15 06:00", "2026-11-15 18:30", "2026-12-15 06:00", "2026-12-15 18:30"),
				sequence(trigger("MONTHLY", 1, ",\"atDays\":{\"type\":\"DAY_OF_MONTH\",\"day\":15}"), "2026-11-15 05:59", 4));
	}

	@Test
	public void testMonthlyBeforeAndAfterTheDay() throws Exception {
		assertEquals(Arrays.asList("2026-11-15 06:00"),
				sequence(trigger("MONTHLY", 1, ",\"atDays\":{\"type\":\"DAY_OF_MONTH\",\"day\":15}"), "2026-11-02 10:00", 1));
		assertEquals(Arrays.asList("2027-01-15 06:00"),
				sequence(trigger("MONTHLY", 2, ",\"atDays\":{\"type\":\"DAY_OF_MONTH\",\"day\":15}"), "2026-11-20 10:00", 1));
	}

}
