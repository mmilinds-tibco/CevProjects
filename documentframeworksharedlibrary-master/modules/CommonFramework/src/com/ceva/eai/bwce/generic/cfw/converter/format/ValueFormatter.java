/**
 * Title:        AnyConverter based on Mendelson Open Source
 * Description:
 * Copyright:    Copyright (c) 2002
 * Company:      TNT Logistics
 * @author NCL
 * @version 1.0
 */
package com.ceva.eai.bwce.generic.cfw.converter.format;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ValueFormatter {

    private final static char RIGHT_ALIGNED = 'R';
    private final static char LEFT_ALIGNED = 'L';
    private final static char ZERO_PADDED = 'Z';
    private final static char LEADING_SIGN = 'E';
    private final static char TRAILING_SIGN = 'F';
    private final static char NO_DECIMAL_POINT = 'D';
    private final static char TRIM = 'T';
    private final static char WHITESPACE = 'W';
    public final static char DATE = 'D';
    public final static char NUMERIC = 'N';
    public final static char ALPHA = 'A';
    public final static char DECIMALCHAR = 'P';

    private void parse_format_options(String options, FormatOptions opts)
            throws FormatException {
        for (int i = 0; i < options.length(); i++) {
            switch (options.charAt(i)) {
                case RIGHT_ALIGNED:
                    opts.alignment = FormatOptions.ARIGHT;
                    break;
                case LEFT_ALIGNED:
                    opts.alignment = FormatOptions.ALEFT;
                    break;
                case ZERO_PADDED:
                    opts.zeropadded = true;
                    break;
                case LEADING_SIGN:
                    opts.sign = FormatOptions.LSIGN;
                    break;
                case TRAILING_SIGN:
                    opts.sign = FormatOptions.TSIGN;
                    break;
                case NO_DECIMAL_POINT:
                    opts.decimalpoint = false;
                    break;
                case WHITESPACE:
                    opts.trim = false;
                    break;
                case TRIM:
                    opts.trim = true;
                    break;
                case DECIMALCHAR:
                    opts.decimalChar = options.charAt(++i);
                    if (opts.decimalChar != '.' && opts.decimalChar != ',') {
                        throw new FormatException(opts.decimalChar + " is not a valid decimal seperator.");
                    }
                    break;
                default:
                    throw new FormatException("No valid parameter " + options.charAt(i));
            }
        }
    }

    private void parse_valueType(String valueType, FormatOptions opts)
            throws FormatException {
        if (valueType.length() < 1) {
            throw new FormatException("Empty type.");
        }

        switch (valueType.charAt(0)) {
            case NUMERIC:
                opts.datatype = NUMERIC;
                opts.alignment = FormatOptions.ARIGHT;
                opts.sign = FormatOptions.NOSIGN;

                if (valueType.length() > 1) {
                    opts.precision = Integer.parseInt(valueType.substring(1));
                }
                break;

            case DATE:
                opts.datatype = DATE;
                opts.alignment = FormatOptions.ALEFT;

                if (valueType.length() > 1) {
                    opts.dateFormat = valueType.substring(1);
                } else {
                    opts.dateFormat = "";
                }
                break;

            case ALPHA:
                opts.datatype = ALPHA;
                opts.alignment = FormatOptions.ALEFT;
                break;

            default:
                throw new FormatException("Unknown datatype " + valueType.charAt(1));
        }
    }

    private String fmt(String value, FormatOptions opts) {
        if (opts.trim) {
            value = value.trim();
            opts.minLength = 0;
        }
        int len = value.length();
        if (len >= opts.minLength) {
            return value;
        }
        int fillWidth = opts.minLength - len;
        StringBuffer fill = new StringBuffer(fillWidth);
        for (int i = 0; i < fillWidth; ++i) {
            if (opts.zeropadded) {
                fill.append('0');
            } else {
                fill.append(' ');
            }
        }
        if (opts.alignment == FormatOptions.ALEFT) {
            return value + fill;
        } else if ((opts.datatype == NUMERIC) && opts.zeropadded
                && value.startsWith("-")) {
            return "-" + fill + value.substring(1);
        } else {
            return fill + value;
        }
    }

    private String scanAlpha(String value, FormatOptions opts) {
        return this.fmt(value, opts);
    }

    private Number scanNumeric(String value, FormatOptions opts)
            throws FormatException {
        if ((value == null) || (value.trim().length() == 0)) {
            return null;
        }
        // fill value buffer with trimmed value */
        StringBuilder valBuf = new StringBuilder(value.trim());
        // check if last character is a sign and move it to the front
        char lastChar = valBuf.charAt(valBuf.length() - 1);
        if ((opts.sign == FormatOptions.TSIGN)
                && (lastChar == '-' || lastChar == '+')) {
            valBuf.insert(0, lastChar);
            valBuf.deleteCharAt(valBuf.length() - 1);
        }
        // insert decimal point if it is not in
        if (!opts.decimalpoint) {
            if ((opts.precision > 0)) {
                if (opts.precision > valBuf.length()) {
                    throw new FormatException("Precision error.");
                }
                valBuf.insert(valBuf.length() - opts.precision, opts.decimalChar);
            }
        } else if (opts.precision > 0 && opts.decimalChar != '.') {
            int decPos = valBuf.indexOf(".");
            // JDK1.3 int decPos = valBuf.toString().indexOf(".");
            if (decPos >= 0) {
                valBuf.deleteCharAt(decPos);
            }
            decPos = valBuf.indexOf(Character.toString(opts.decimalChar));
            // JDK1.3 decPos = valBuf.toString().indexOf(opts.decimalChar);
            if (decPos >= 0) {
                valBuf.setCharAt(decPos, '.');
            }
        }

        // return integer or double, depending on the precision wanted
        if (opts.precision </*=*/ 0) {
            return Integer.valueOf(valBuf.toString());
        } else {
            return Double.valueOf(valBuf.toString());
        }
    }

    private Date scanDate(String value, FormatOptions opts)
            throws FormatException {
        // create dateformatter
        SimpleDateFormat formatter = new SimpleDateFormat(opts.dateFormat);
        // do strict date parsing
        formatter.setLenient(false);
        Date date = null;
        try {
            // format date
            date = formatter.parse(value.trim());
        } catch (ParseException e) {
            throw new FormatException(value.trim()
                    + " is not conform with format "
                    + opts.dateFormat);
        }
        return date;
    }

    public Object scanValue(int minLength, String value, String valueType,
            String options) throws FormatException {
        Object obj = null;
        // create format option instance
        FormatOptions opts = new FormatOptions();
        opts.minLength = minLength;
        // parse the value type
        this.parse_valueType(valueType, opts);
        // parse the formatoptions
        this.parse_format_options(options, opts);
        switch (opts.datatype) {
            case NUMERIC:
                obj = this.scanNumeric(value, opts);
                break;
            case DATE:
                obj = this.scanDate(value, opts);
                break;
            default: // default is alphanumeric
                obj = this.scanAlpha(value, opts);
                break;
        }
        opts = null;
        return obj;
    }

    public String toPlainString(BigDecimal bd) {
        if (bd.scale() < 0) {
            bd = bd.setScale(0);
        }
        if (bd.scale() == 0) /* No decimal point */ {
            return bd.unscaledValue().toString();
        }
        return getValueString(bd.signum(), bd.unscaledValue().abs().toString(), bd.scale());
    }

    /* Returns a digit.digit string */
    private String getValueString(int signum, String intString, int scale) {
        /* Insert decimal point */
        StringBuffer buf;
        int insertionPoint = intString.length() - scale;
        if (insertionPoint == 0) {  /* Point goes right before intVal */
            return (signum < 0 ? "-0." : "0.") + intString;
        } else if (insertionPoint > 0) { /* Point goes inside intVal */
            buf = new StringBuffer(intString);
            buf.insert(insertionPoint, '.');
            if (signum < 0) {
                buf.insert(0, '-');
            }
        } else { /* We must insert zeros between point and intVal */
            buf = new StringBuffer(3 - insertionPoint + intString.length());
            buf.append(signum < 0 ? "-0." : "0.");
            for (int i = 0; i < -insertionPoint; i++) {
                buf.append('0');
            }
            buf.append(intString);
        }
        return buf.toString();
    }

    private String formatNumeric(Object value, FormatOptions opts)
            throws FormatException {
        if (!(value instanceof Number)) {
            throw new FormatException("Object is not a number.");
        }
        StringBuilder buf = new StringBuilder();
        double dbl = ((Number) value).doubleValue();
        boolean neg = (dbl < 0);
        if (neg) {
            dbl *= -1;
        }
        if (opts.precision >= 0) {
            BigDecimal bd = new BigDecimal(dbl);            
            bd = bd.setScale(opts.precision, RoundingMode.HALF_UP);

            buf.append(toPlainString(bd));
            if (bd.scale() < opts.precision) {
                // scale is less then wanted, so append zero's
                for (int i = 0; i < (opts.precision - bd.scale()); i++) {
                    buf.append('0');
                }
            }
        } else {
            buf.append(dbl);
        }
        if (!opts.decimalpoint) {
            // remove decimal point from buffer
            int decPos = buf.toString().indexOf('.');
            if (decPos > 0) {
                buf.deleteCharAt(decPos);
            }
        } else if (opts.decimalChar != '.') {
            int decChar = buf.indexOf(".");
            // JDK1.3 int decChar = buf.toString().indexOf(".");
            if (decChar >= 0) {
                buf.setCharAt(decChar, opts.decimalChar);
            }
        }

        if (opts.sign == FormatOptions.TSIGN) {
            if (neg) {
                buf.append('-');
            } else {
                buf.append('+');
            }
        } else {
            if (neg) {
                buf.insert(0, '-');
            }
        }
        return this.fmt(buf.toString(), opts);
    }

    private String formatDate(Object value, FormatOptions opts)
            throws FormatException {
        if (!(value instanceof Date)) {
            throw new FormatException("Object is not a date.");
        }
        SimpleDateFormat formatter = new SimpleDateFormat();
        formatter.applyPattern(opts.dateFormat);
        return (formatter.format((Date) value));
    }

    private String formatAlpha(Object value, FormatOptions opts)
            throws FormatException {
        return this.fmt(value.toString(), opts);
    }

    public String formatValue(int minLength, Object value, String valueType,
            String options) throws FormatException {
        String result = "";
        // create format option instance
        FormatOptions opts = new FormatOptions();
        opts.minLength = minLength;
        // parse the value type
        this.parse_valueType(valueType, opts);
        // parse the formatoptions
        this.parse_format_options(options, opts);
        switch (opts.datatype) {
            case NUMERIC:
                result = this.formatNumeric(value, opts);
                break;
            case DATE:
                result = this.formatDate(value, opts);
                break;
            default: // default is alphanumeric
                result = this.formatAlpha(value, opts);
                break;
        }
        opts = null;
        return result;
    }

    public String convert(int srcLen, String srcValue, String srcType,
            String srcOptions, int destLen, String dstType,
            String dstOptions) throws FormatException {
        Object tmp = this.scanValue(srcLen, srcValue, srcType, srcOptions);
        return this.formatValue(destLen, tmp, dstType, dstOptions);
    }

    public boolean isMissValue(String srcValue, String srcOptions, String dstOptions) {
        boolean res = false;
        try {
            Object tmp = this.scanValue(0, srcValue, Character.toString(ALPHA), srcOptions);
            res = (this.formatValue(0, tmp, Character.toString(ALPHA), dstOptions).length()<=0);
        } catch (FormatException fe) {
            res = true;
        }
        return res;
    }

    /** determines if a value is a missValue
     *  @param value of which to determine whether it is missed
     *  @param type of value
     */
    public boolean isMissValue(String value, String type) {
        /* if only spaces then value is missed */
        return (value.trim().length() <= 0);
    }

    /**Escaped some characters in a passed text
     * @param text Text that includes perhaps some characters to be escaped
     * @param escChar Escape character used to escape
     * @param arrayList List with String to be escaped. For example in
     * EDIFACT the default delimiters are "+", ":", "'"
     */
    public static String escape(String text, String escChar, List<String> arrayList) {
        //escape the escape character itself
        text = ValueFormatter.replace(text, escChar, escChar + escChar);

        for (int i = 0; i < arrayList.size(); i++) {
            String refChar = arrayList.get(i);
            if (refChar != null && !refChar.equals(escChar)) {
                text = ValueFormatter.replace(text, refChar, escChar + refChar);
            }
        }

        return text;
    }

    /** Replaces the string tag by the string replacement in the sourceString
     * @param source Source string
     * @param tag  String that will be replaced
     * @param replacement String that will replace the tag
     * @return String that contains the replaced values
     */
    private static String replace(String source, String tag, String replacement) {
        if (source == null) {
            return null;
        }
        int i = 0;
        while ((i >= 0) && (i < source.length())) {
            i = source.indexOf(tag, i);
            if (i >= 0) {
                source = source.substring(0, i) + replacement
                        + source.substring(i + tag.length());
                i += replacement.length();
            }
        }
        return source;
    }

    // NCL 20040712 Made into static inner class
    static private class FormatOptions {

        final static int ALEFT = 0;
        final static int ARIGHT = 1;
        final static int NOSIGN = 0;
        final static int LSIGN = 1;
        final static int TSIGN = 2;
        int alignment = ARIGHT;
        int sign = NOSIGN;
        boolean decimalpoint = true;
        boolean zeropadded = false;
        boolean trim = false;
        int datatype = ALPHA;
        int precision = 0;
        int minLength = 0;
        String dateFormat;
        char decimalChar = '.';
    }
    /*
    <DataElement ediOptions="ZD" ediType="N3" maxLength="12" maxRepeat="1" minLength="12" minRepeat="0" name="weight_total_consignment" xmlOptions="T" xmlType="N3"/>
     */

    public static void main(String[] args) throws Exception {
        ValueFormatter form = new ValueFormatter();
        System.out.println(form.convert(12, "000000001234", "N3", "ZD", 12, "N3", "T"));
        /* String srcValue = "12122002T120000GMT";
        System.out.println("|" + form.scanValue(0, "0003,689", "N3", "ZP,").toString() + "|");
        System.out.println(form.convert(18, srcValue, "DddMMyyyy'T'HHmmssz", "", 18, "DddMMyyyy'T'HHmmssz", ""));
        Object num = form.scanValue(11, "001000 ", "N3", "LZ");
        System.out.println("preserve:|" + form.formatValue(18,num,"N2","W")+"|");
        System.out.println("trim:|" + form.formatValue(18,num,"N2","T")+"|");
        System.out.println("|" + form.formatValue(18,num,"N10","T")+"|");
        System.out.println("|" + form.scanValue(11, "0000012345-", "N3", "DF").toString() + "|");
        System.out.println("|" + form.scanValue(8, "11/01/27", "Dyy/MM/dd", "").toString()+ "|");
        System.out.println("|" + form.scanValue(8, "21/01/01", "Dyy/MM/dd", "").toString()+ "|");
        System.out.println("|" + form.scanValue(30, "-Niels", "A", "ZLT").toString() + "|");
        System.out.println("|" + form.formatValue(10, new Integer(345), "N", "ZDF" ) + "|" );
        System.out.println("|" + form.scanValue(11, "0000012.345", "N3", "P,").toString() + "|");
        System.out.println("|" + form.convert(18, "0000012.345", "N3", "P.", 18, "N4", "P,")+"|");*/
    }
}
