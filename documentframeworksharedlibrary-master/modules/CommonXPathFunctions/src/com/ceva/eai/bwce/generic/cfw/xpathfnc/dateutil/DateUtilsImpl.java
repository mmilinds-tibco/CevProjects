/*
 * DateUtils.java
 */
package com.ceva.eai.bwce.generic.cfw.xpathfnc.dateutil;

import java.text.ParseException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.TimeZone;

import com.ceva.eai.bwce.generic.cfw.xpathfnc.utils.CalendarFormatter;
import com.tibco.xml.cxf.common.annotations.*;

@XPathFunctionGroup(category = "Ceva Date Utils", prefix = "dateutil", namespace = "urn:ceva:eai:bwce:cfw:doc:xpathfnc:dateutil", helpText = "Ceva Data functions")

public class DateUtilsImpl {

	@XPathFunction(helpText = "This function helps to convert Date to JDEJulain format", parameters = { @XPathFunctionParameter(name = "iYear", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "iMonth", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "iDay", optional = false, optionalValue = "") })
	public int convertDateToJDEJulian(int iYear, int iMonth, int iDay) {

		GregorianCalendar gcCalendar = new GregorianCalendar();

		gcCalendar.set(Calendar.YEAR, iYear);
		gcCalendar.set(Calendar.MONTH, iMonth - 1);
		gcCalendar.set(Calendar.DAY_OF_MONTH, iDay);

		int iDayOfYear;
		iDayOfYear = gcCalendar.get(Calendar.DAY_OF_YEAR);

		int iJDEDate;
		iJDEDate = (iYear - 1900) * 1000 + iDayOfYear;

		return iJDEDate;
	}

	@XPathFunction(helpText = "This function helps to convert Date to Timestamp", parameters = { @XPathFunctionParameter(name = "date", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "format", optional = false, optionalValue = "") })
	public long convertDateToTimestamp(String date, String format) {
		long time = -1;
		try {
			SimpleDateFormat sdf = new SimpleDateFormat(format);
			Date d = sdf.parse(date);

			Calendar c = Calendar.getInstance();
			c.setTime(d);
			time = c.getTimeInMillis();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return time;
	}

	@XPathFunction(helpText = "This function helps to validate JDEJulian Date Format", parameters = { @XPathFunctionParameter(name = "julianDate", optional = false, optionalValue = "") })
	public boolean isValidJDEJulian(String julianDate) throws Exception {
		boolean result = false;
		// check length
		if (julianDate != null && julianDate.length() == 6) {
			int dayOfYear = Integer.parseInt(julianDate.substring(3));
			result = ((dayOfYear >= 1) && dayOfYear <= 366);

		}
		return result;
	}

	@XPathFunction(helpText = "This function helps to convert JDEJulain format to Date String", parameters = { @XPathFunctionParameter(name = "julianDate", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "format", optional = false, optionalValue = "") })
	public String convertJDEJulianToDateStr(int julianDate, String format) {
		String result = "";
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyddd");
			Date date = sdf.parse(Long.toString(julianDate + 1900000));
			sdf.applyPattern(format);
			result = sdf.format(date);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return result;
	}

	private Date parseDate(String datestr, String format) throws ParseException {
		SimpleDateFormat simpledateformat = new SimpleDateFormat(format);
		ParsePosition parseposition = new ParsePosition(0);
		Date date = simpledateformat.parse(datestr, parseposition);
		int i = parseposition.getErrorIndex();
		if (i != -1) {
			ParseException parseexception = new ParseException(datestr, i);
			throw parseexception;
		} else {
			return date;
		}
	}

	@XPathFunction(helpText = "This function helps to convert datestr to JDEJulain using given format", parameters = { @XPathFunctionParameter(name = "datestr", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "format", optional = false, optionalValue = "") })
	public int convertDateStrToJDEJulian(String datestr, String format) {
		Date date;
		try {
			date = parseDate(datestr, format);
		} catch (ParseException parseexception) {
			throw new RuntimeException(parseexception);
		}
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		int year = cal.get(Calendar.YEAR);
		int month = cal.get(Calendar.MONTH) + 1;
		int day = cal.get(Calendar.DAY_OF_MONTH);
		int jul = convertDateToJDEJulian(year, month, day);
		return jul;
	}

	@XPathFunction(helpText = "This function helps to local DateTime to GMT", parameters = { @XPathFunctionParameter(name = "localDateTime", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "dateTimeFormat", optional = false, optionalValue = "") })
	public String localDateTimeToGMT(String localDateTime, String dateTimeFormat) {
		try {
			SimpleDateFormat sdf = new SimpleDateFormat(dateTimeFormat);
			sdf.setLenient(false);

			Date date = sdf.parse(localDateTime.trim());
			sdf.setTimeZone(TimeZone.getTimeZone("GMT"));

			return sdf.format(date);
		} catch (ParseException pe) {
			throw new RuntimeException(pe);
		}
	}

	@XPathFunction(helpText = "This function helps to convert GMT to local DateTime", parameters = { @XPathFunctionParameter(name = "gmtDateTime", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "dateTimeFormat", optional = false, optionalValue = "") })
	public String gmtToLocalDateTime(String gmtDateTime, String dateTimeFormat) {
		try {
			SimpleDateFormat sdf = new SimpleDateFormat(dateTimeFormat);
			TimeZone localTZ = sdf.getTimeZone();
			sdf.setLenient(false);
			sdf.setTimeZone(TimeZone.getTimeZone("GMT"));

			Date date = sdf.parse(gmtDateTime.trim());
			sdf.setTimeZone(localTZ);

			return sdf.format(date);
		} catch (ParseException pe) {
			throw new RuntimeException(pe);
		}
	}

	@XPathFunction(helpText = "This function helps to convert srcDateTime to destDateTime Zone", parameters = { @XPathFunctionParameter(name = "srcDateTime", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "srcFormat", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "sourceTZ", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "destFormat", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "destTZ", optional = false, optionalValue = "") })
	public String changeTimeZone(String srcDateTime, String srcFormat, String sourceTZ, String destFormat, String destTZ) {
		try {
			SimpleDateFormat sdf = new SimpleDateFormat(srcFormat);
			sdf.setLenient(false);
			sdf.setTimeZone(TimeZone.getTimeZone(sourceTZ));
			Date date = sdf.parse(srcDateTime.trim());
			sdf.setTimeZone(TimeZone.getTimeZone(destTZ));
			sdf.applyPattern(destFormat);
			return sdf.format(date);
		} catch (ParseException pe) {
			throw new RuntimeException(pe);
		}
	}

	@XPathFunction(helpText = "This function helps to find the difference in milli sec for two given dates", parameters = { @XPathFunctionParameter(name = "dateTimeOne", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "dateTimeTwo", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "dateFormat", optional = false, optionalValue = "") })
	public long getDateDifferenceMS(String dateTimeOne, String dateTimeTwo, String dateFormat) {
		long result = -1;
		try {
			SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
			Date date1 = sdf.parse(dateTimeOne);
			Date date2 = sdf.parse(dateTimeTwo);
			result = date2.getTime() - date1.getTime();
		} catch (ParseException pe) {
			throw new RuntimeException(pe);
		}
		return result;
	}

	@XPathFunction(helpText = "This function helps to convert DateTime to EPOC", parameters = { @XPathFunctionParameter(name = "dateStr", optional = false, optionalValue = "") })
	public long xsdDateTimeToEPOC(String dateStr) {
		long time = -1;
		try {
			ClassLoader cl = Thread.currentThread().getContextClassLoader();
			try {
				Thread.currentThread().setContextClassLoader(DateUtilsImpl.class.getClassLoader());
				Calendar cal = jakarta.xml.bind.DatatypeConverter.parseDateTime(dateStr);
				time = cal.getTimeInMillis();
			} finally {
				Thread.currentThread().setContextClassLoader(cl);
			}
		} catch (Throwable e) {
			throw new RuntimeException("error on xsdDateTimeToEPOC " + e, e);
		}
		return time;
	}

	@XPathFunction(helpText = "This function helps to convert EPOC to DateTime", parameters = { @XPathFunctionParameter(name = "unixtime", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "timezone", optional = false, optionalValue = "") })
	public String EPOCToXsdDateTime(long unixtime, String timezone) {
		Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(timezone));
		cal.setTimeInMillis(unixtime);
		// javax.xml.bind.DatatypeConverter.printDateTime(cal);
		return CalendarFormatter.doFormat("%Y-%M-%DT%h:%m:%s%z", cal);
	}

	@XPathFunction(helpText = "This function helps to DateTime to UTC", parameters = { @XPathFunctionParameter(name = "dateTime", optional = false, optionalValue = "") })
	public String xsdDateTimeToUTC(String dateTime) {
		String result = "";
		try {
			ClassLoader cl = Thread.currentThread().getContextClassLoader();
			try {
				Thread.currentThread().setContextClassLoader(DateUtilsImpl.class.getClassLoader());
				Calendar cal = jakarta.xml.bind.DatatypeConverter.parseDateTime(dateTime);
				Calendar cal2 = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
				cal2.setTime(cal.getTime());
				// javax.xml.bind.DatatypeConverter.printDateTime(cal2);
				result = CalendarFormatter.doFormat("%Y-%M-%DT%h:%m:%s%z", cal2);
			} finally {
				Thread.currentThread().setContextClassLoader(cl);
			}
		} catch (Exception e) {
			throw e;
		}
		return result;
	}

	@XPathFunction(helpText = "This function helps to validate DateTime", parameters = { @XPathFunctionParameter(name = "dateTime", optional = false, optionalValue = "") })
	public boolean isValidXsdDateTime(String dateTime) {
		boolean result = false;
		try {
			ClassLoader cl = Thread.currentThread().getContextClassLoader();
			try {
				Thread.currentThread().setContextClassLoader(DateUtilsImpl.class.getClassLoader());
				jakarta.xml.bind.DatatypeConverter.parseDateTime(dateTime);
				result = true;
			} finally {
				Thread.currentThread().setContextClassLoader(cl);
			}
		} catch (Exception e) {
			result = false;
		}
		return result;
	}

	@XPathFunction(helpText = "This function helps to ", parameters = { @XPathFunctionParameter(name = "dateTime", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "timezone", optional = false, optionalValue = "") })
	public String xsdDateTimeToTZ(String dateTime, String timezone) {
		String result = "";
		try {
			ClassLoader cl = Thread.currentThread().getContextClassLoader();
			try {
				Thread.currentThread().setContextClassLoader(DateUtilsImpl.class.getClassLoader());
				Calendar cal = jakarta.xml.bind.DatatypeConverter.parseDateTime(dateTime);
				Calendar cal2 = Calendar.getInstance(TimeZone.getTimeZone(timezone));
				cal2.setTime(cal.getTime());
				// javax.xml.bind.DatatypeConverter.printDateTime(cal2);
				result = CalendarFormatter.doFormat("%Y-%M-%DT%h:%m:%s%z", cal2);
			} finally {
				Thread.currentThread().setContextClassLoader(cl);
			}
		} catch (Exception e) {
			throw e;
		}
		return result;
	}

	@XPathFunction(helpText = "This function helps to  convert DateTime to UTC Format", parameters = { @XPathFunctionParameter(name = "dateTime", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "dateFormat", optional = false, optionalValue = "") })
	public String xsdDateTimeToUTCFormatted(String dateTime, String dateFormat) {
		String result = "";
		ClassLoader cl = Thread.currentThread().getContextClassLoader();
		try {
			Thread.currentThread().setContextClassLoader(DateUtilsImpl.class.getClassLoader());
			Calendar cal = jakarta.xml.bind.DatatypeConverter.parseDateTime(dateTime);
			final TimeZone tz = TimeZone.getTimeZone("UTC");
			final SimpleDateFormat formatter = new SimpleDateFormat(dateFormat);
			formatter.setTimeZone(tz);
			result = formatter.format(cal.getTime());
		} finally {
			Thread.currentThread().setContextClassLoader(cl);
		}
		return result;
	}

	@XPathFunction(helpText = "This function helps to DateTime To TZFormatted", parameters = { @XPathFunctionParameter(name = "dateTime", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "dateFormat", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "timezone", optional = false, optionalValue = "") })
	public String xsdDateTimeToTZFormatted(String dateTime, String dateFormat, String timezone) {
		String result = "";
		ClassLoader cl = Thread.currentThread().getContextClassLoader();
		try {
			Thread.currentThread().setContextClassLoader(DateUtilsImpl.class.getClassLoader());
			Calendar cal = jakarta.xml.bind.DatatypeConverter.parseDateTime(dateTime);
			final TimeZone tz = TimeZone.getTimeZone(timezone);
			final SimpleDateFormat formatter = new SimpleDateFormat(dateFormat);
			formatter.setTimeZone(tz);
			result = formatter.format(cal.getTime());
		} finally {
			Thread.currentThread().setContextClassLoader(cl);
		}
		return result;
	}

	@XPathFunction(helpText = "This function helps to convert dateTime to given dateFormat", parameters = { @XPathFunctionParameter(name = "dateTime", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "dateFormat", optional = false, optionalValue = "") })
	public String xsdDateTimeToFormatted(String dateTime, String dateFormat) {
		String result = "";
		ClassLoader cl = Thread.currentThread().getContextClassLoader();
		try {
			Thread.currentThread().setContextClassLoader(DateUtilsImpl.class.getClassLoader());
			Calendar cal = jakarta.xml.bind.DatatypeConverter.parseDateTime(dateTime);
			final SimpleDateFormat formatter = new SimpleDateFormat(dateFormat);
			result = formatter.format(cal.getTime());
		} finally {
			Thread.currentThread().setContextClassLoader(cl);
		}
		return result;
	}

	@XPathFunction(helpText = "This function helps to parse dateTime with given TimeZone", parameters = { @XPathFunctionParameter(name = "dateTimeStr", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "dateTimeFormat", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "timezoneName", optional = false, optionalValue = "") })
	public String parseDateTimeWithTZ(String dateTimeStr, String dateTimeFormat, String timezoneName) {
		try {
			SimpleDateFormat sdf = new SimpleDateFormat(dateTimeFormat);
			sdf.setTimeZone(TimeZone.getTimeZone(timezoneName));
			sdf.setLenient(false);
			sdf.parse(dateTimeStr.trim());
			// javax.xml.bind.DatatypeConverter.printDateTime(sdf.getCalendar());
			return CalendarFormatter.doFormat("%Y-%M-%DT%h:%m:%s%z", sdf.getCalendar());
		} catch (ParseException pe) {
			throw new RuntimeException(pe);
		}
	}

	/**
	 * Adds the number of days to the given days and returns the date in the same
	 * format
	 *
	 * @param startDate    Date to start with
	 * @param inDateFormat Date format of the startDate
	 * @param inc          Number of days to add
	 */
	@XPathFunction(helpText = "This function helps to add number of days to date and returns new date in same format", parameters = { @XPathFunctionParameter(name = "startDate", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inDateFormat", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "inc", optional = false, optionalValue = "") })
	public String addDays(String startDate, String inDateFormat, int inc) {
		return (addDaysFormatted(startDate, inDateFormat, inc, inDateFormat));
	}

	/**
	 * Adds the number of days to the given days and returns the next working date
	 * in the same format
	 *
	 * @param startDate    Date to start with
	 * @param inDateFormat Date format of the startDate
	 * @param inc          Number of days to add
	 */
	@XPathFunction(helpText = "Adds the number of days to the given days and returns the next working date in the same format", parameters = { @XPathFunctionParameter(name = "startDate", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inDateFormat", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "inc", optional = false, optionalValue = "") })
	public String addDaysWorkDay(String startDate, String inDateFormat, int inc) {
		return (addDaysFormattedWorkDay(startDate, inDateFormat, inc, inDateFormat));
	}

	/**
	 * Adds the number of days to the given days and returns the date in the passed
	 * new format
	 *
	 * @param startDate     Date to start with
	 * @param inDateFormat  Date format of the startDate
	 * @param inc           Number of days to add
	 * @param outDateFormat Format of the output date
	 */
	@XPathFunction(helpText = "Adds the number of days to the given days and returns the date in the passed new format", parameters = { @XPathFunctionParameter(name = "startDate", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inDateFormat", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "inc", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "outDateFormat", optional = false, optionalValue = "") })
	public String addDaysFormatted(String startDate, String inDateFormat, int inc, String outDateFormat) {
		SimpleDateFormat formatter = new SimpleDateFormat(inDateFormat);
		Date date = null;

		try {
			date = formatter.parse(startDate);
		} catch (ParseException e) {
			return "";
		}

		GregorianCalendar calendar = (GregorianCalendar) Calendar.getInstance(Locale.getDefault());
		calendar.setTime(date);
		calendar.add(Calendar.DAY_OF_MONTH, inc);
		formatter.applyPattern(outDateFormat);

		return (formatter.format(calendar.getTime()));
	}

	/**
	 * Adds the number of days to the given days and returns the next working date
	 * in the passed new format
	 *
	 * @param startDate     Date to start with
	 * @param inDateFormat  Date format of the startDate
	 * @param inc           Number of days to add
	 * @param outDateFormat Format of the output date
	 */
	@XPathFunction(helpText = "Adds the number of days to the given days and returns the next working date in the passed new format", parameters = { @XPathFunctionParameter(name = "startDate", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inDateFormat", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "inc", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "outDateFormat", optional = false, optionalValue = "") })
	public String addDaysFormattedWorkDay(String startDate, String inDateFormat, int inc, String outDateFormat) {
		SimpleDateFormat formatter = new SimpleDateFormat(inDateFormat);
		Date date = null;

		try {
			date = formatter.parse(startDate);
		} catch (ParseException e) {
			return "";
		}

		GregorianCalendar calendar = (GregorianCalendar) Calendar.getInstance(Locale.getDefault());
		calendar.setTime(date);
		calendar.add(Calendar.DAY_OF_MONTH, inc);
		int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
		if (dayOfWeek == Calendar.SATURDAY) {
			calendar.add(Calendar.DAY_OF_MONTH, 2);
		} else if (dayOfWeek == Calendar.SUNDAY) {
			calendar.add(Calendar.DAY_OF_MONTH, 1);
		}
		formatter.applyPattern(outDateFormat);

		return (formatter.format(calendar.getTime()));
	}

	/**
	 * Subtract the number of days to the given days and returns the previous
	 * working date in the same format
	 *
	 * @param startDate    Date to start with
	 * @param inDateFormat Date format of the startDate
	 * @param decr         Number of days to add
	 */
	@XPathFunction(helpText = "Subtract the number of days to the given days and returns the previous working date in the same format", parameters = { @XPathFunctionParameter(name = "startDate", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inDateFormat", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "decr", optional = false, optionalValue = "") })
	public String prevDaysWorkDay(String startDate, String inDateFormat, int decr) {
		return (prevDaysFormattedWorkDay(startDate, inDateFormat, decr, inDateFormat));
	}

	/**
	 * Subtract number of days to the given days and returns the next working date
	 * in the passed new format
	 *
	 * @param startDate     Date to start with
	 * @param inDateFormat  Date format of the startDate
	 * @param decr          Number of days to add
	 * @param outDateFormat Format of the output date
	 */
	@XPathFunction(helpText = "Subtract number of days to the given days and returns the next working date in the passed new format", parameters = { @XPathFunctionParameter(name = "startDate", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inDateFormat", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "decr", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "outDateFormat", optional = false, optionalValue = "") })
	public String prevDaysFormattedWorkDay(String startDate, String inDateFormat, int decr, String outDateFormat) {
		SimpleDateFormat formatter = new SimpleDateFormat(inDateFormat);
		Date date = null;
		try {
			date = formatter.parse(startDate);
		} catch (ParseException e) {
			return "";
		}
		GregorianCalendar calendar = (GregorianCalendar) Calendar.getInstance(Locale.getDefault());
		calendar.setTime(date);
		calendar.add(Calendar.DAY_OF_MONTH, -decr);
		int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
		if (dayOfWeek == Calendar.SATURDAY) {
			calendar.add(Calendar.DAY_OF_MONTH, -1);
		} else if (dayOfWeek == Calendar.SUNDAY) {
			calendar.add(Calendar.DAY_OF_MONTH, -2);
		}
		formatter.applyPattern(outDateFormat);

		return (formatter.format(calendar.getTime()));
	}

	/**
	 * Returns the first day of the week of the given date, that means MONDAY. If
	 * the give date is a monday, it will return the given date.
	 *
	 * @param startDate     Date to compute
	 * @param inDataFormat  Format of the given startDate
	 * @param outDateFormat Outgoing format of the result
	 */
	@XPathFunction(helpText = "Returns the first day of the week of the given date, that means MONDAY. If the give date is a monday, it will return the given date.", parameters = { @XPathFunctionParameter(name = "startDate", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inDateFormat", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "outDateFormat", optional = false, optionalValue = "") })
	public String getBeginOfWeekFormatted(String startDate, String inDateFormat, String outDateFormat) {
		SimpleDateFormat formatter = new SimpleDateFormat(inDateFormat);
		Date date = null;

		try {
			date = formatter.parse(startDate);
		} catch (ParseException e) {
			return "";
		}

		GregorianCalendar calendar = (GregorianCalendar) Calendar.getInstance(Locale.getDefault());
		calendar.setTime(date);

		// sub difference of days to last monday
		calendar.add(Calendar.DAY_OF_WEEK, Calendar.MONDAY - calendar.get(Calendar.DAY_OF_WEEK));
		formatter.applyPattern(outDateFormat);

		return (formatter.format(calendar.getTime()));
	}

	/**
	 * Returns the first day of the week of the given date, that means MONDAY. If
	 * the given date is a monday, it will return the given date. The outgoing
	 * format will be the same as the incoming format.
	 *
	 * @param startDate    Date to compute
	 * @param inDataFormat Format of the given startDate
	 */
	@XPathFunction(helpText = "Returns the first day of the week of the given date, that means MONDAY. If the given date is a monday, it will return the given date. The outgoing format will be the same as the incoming format.", parameters = { @XPathFunctionParameter(name = "startDate", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inDateFormat", optional = false, optionalValue = "") })
	public String getBeginOfWeek(String startDate, String inDateFormat) {
		return (getBeginOfWeekFormatted(startDate, inDateFormat, inDateFormat));
	}

	/**
	 * Returns the last working day of the week of the given date, that means
	 * FRIDAY. If the give date is a friday, it will return the given date.
	 *
	 * @param startDate     Date to compute
	 * @param inDataFormat  Format of the given startDate
	 * @param outDateFormat Outgoing format of the result
	 */
	@XPathFunction(helpText = "Returns the last working day of the week of the given date, that means FRIDAY. If the give date is a friday, it will return the given date.", parameters = { @XPathFunctionParameter(name = "startDate", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inDateFormat", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "outDateFormat", optional = false, optionalValue = "") })
	public String getEndOfWeekFormatted(String startDate, String inDateFormat, String outDateFormat) {
		SimpleDateFormat formatter = new SimpleDateFormat(inDateFormat);
		Date date = null;

		try {
			date = formatter.parse(startDate);
		} catch (ParseException e) {
			return "";
		}

		GregorianCalendar calendar = (GregorianCalendar) Calendar.getInstance(Locale.getDefault());
		calendar.setTime(date);

		// add number of days to next FRIDAY
		calendar.add(Calendar.DAY_OF_WEEK, Calendar.FRIDAY - calendar.get(Calendar.DAY_OF_WEEK));
		formatter.applyPattern(outDateFormat);

		return (formatter.format(calendar.getTime()));
	}

	/**
	 * Returns the first day of the week of the given date, that means FRIDAY. If
	 * the given date is a friday, it will return the given date. The outgoing
	 * format will be the same as the incoming format.
	 *
	 * @param startDate    Date to compute
	 * @param inDataFormat Format of the given startDate
	 */
	@XPathFunction(helpText = "Returns the first day of the week of the given date, that means FRIDAY. If the given date is a friday, it will return the given date. The outgoing format will be the same as the incoming format.", parameters = { @XPathFunctionParameter(name = "startDate", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inDateFormat", optional = false, optionalValue = "") })
	public String getEndOfWeek(String startDate, String inDateFormat) {
		return (getEndOfWeekFormatted(startDate, inDateFormat, inDateFormat));
	}

	/**
	 * Returns the date of the first day of the month.
	 *
	 * @param startDate     Date to compute
	 * @param inDateFormat  Format of the given date
	 * @param outDateFormat Output format of the computed date
	 */
	@XPathFunction(helpText = "Returns the date of the first day of the month.", parameters = { @XPathFunctionParameter(name = "startDate", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inDateFormat", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "outDateFormat", optional = false, optionalValue = "") })
	public String getBeginOfMonthFormatted(String startDate, String inDateFormat, String outDateFormat) {
		SimpleDateFormat formatter = new SimpleDateFormat(inDateFormat);
		Date date = null;

		try {
			date = formatter.parse(startDate);
		} catch (ParseException e) {
			return "";
		}

		GregorianCalendar calendar = (GregorianCalendar) Calendar.getInstance(Locale.getDefault());
		calendar.setTime(date);

		// Set month day to first
		calendar.set(Calendar.DAY_OF_MONTH, 1);
		formatter.applyPattern(outDateFormat);

		return (formatter.format(calendar.getTime()));
	}

	/**
	 * Returns the date of the first day of the month. The return format is the same
	 * as the passed one
	 *
	 * @param startDate    Date to compute
	 * @param inDateFormat Format of the given date
	 */
	@XPathFunction(helpText = "Returns the date of the first day of the month. The return format is the same as the passed one", parameters = { @XPathFunctionParameter(name = "startDate", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inDateFormat", optional = false, optionalValue = "") })
	public String getBeginOfMonth(String startDate, String inDateFormat) {
		return (getBeginOfMonthFormatted(startDate, inDateFormat, inDateFormat));
	}

	/**
	 * Returns the date of the last day of the month, this means NOT the last
	 * working day!
	 *
	 * @param startDate     Date to compute
	 * @param inDateFormat  Format of the given date
	 * @param outDateFormat Output format of the computed date
	 */
	@XPathFunction(helpText = "Returns the date of the last day of the month, this means NOT the last working day!", parameters = { @XPathFunctionParameter(name = "startDate", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inDateFormat", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "outDateFormat", optional = false, optionalValue = "") })
	public String getEndOfMonthFormatted(String startDate, String inDateFormat, String outDateFormat) {
		SimpleDateFormat formatter = new SimpleDateFormat(inDateFormat);
		Date date = null;

		try {
			date = formatter.parse(startDate);
		} catch (ParseException e) {
			return "";
		}

		GregorianCalendar calendar = (GregorianCalendar) Calendar.getInstance(Locale.getDefault());
		calendar.setTime(date);

		// Set first day of next month and sub one day
		calendar.add(Calendar.MONTH, 1);
		calendar.set(Calendar.DAY_OF_MONTH, 1);
		calendar.add(Calendar.DAY_OF_MONTH, -1);

		formatter.applyPattern(outDateFormat);

		return (formatter.format(calendar.getTime()));
	}

	/**
	 * Returns the date of the last day of the month. The return format is the same
	 * as the passed one. This will not return the last WORKING day of the month!
	 *
	 * @param startDate    Date to compute
	 * @param inDateFormat Format of the given date
	 */
	@XPathFunction(helpText = "Returns the date of the last day of the month. The return format is the same as the passed one. This will not return the last WORKING day of the month!", parameters = { @XPathFunctionParameter(name = "startDate", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "inDateFormat", optional = false, optionalValue = "") })
	public String getEndOfMonth(String startDate, String inDateFormat) {
		return (getEndOfMonthFormatted(startDate, inDateFormat, inDateFormat));
	}

	static String lastUniqueCurDateTime = "";

	@XPathFunction(helpText = "", parameters = {})
	synchronized public String getUniqueCurDateTime() {
		String result = null;
		try {

			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
			sdf.setLenient(false);

			boolean matches = false;
			do {
				result = sdf.format(new Date());
				matches = result.equals(lastUniqueCurDateTime);
			} while (matches);
			lastUniqueCurDateTime = result;
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return result;
	}

	@XPathFunction(helpText = "Used to get the CurrentDateTime", parameters = { @XPathFunctionParameter(name = "dateFormat", optional = false, optionalValue = "") })
	public String getCurrentDateTime(String dateFormat) {
		try {
			SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
			sdf.setLenient(false);

			return sdf.format(new Date());
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

}
