package com.ceva.eai.bwce.generic.cfw.converter.utils;

final public class Messages {
	/** Error messages */
	public final static String DATANODE_NOTFOUND = "The data {0} was found in the XML data. I was unable to find "
			+ " a relating element in the formatdescription.";
	public final static String FIELD_CUT = "Warning: The content of the data element {0} with the value \"{1}\" was cut to \"{2}\".";
	public final static String FIELD_EXPAND = "Warning: The content of the data element {0} with the value \"{1}\" was expanded to \"{2}\".";

	// EDI --> XML errors and warnings
	public final static String MANDATORY_STRUCTURE_WITHID_MISSING = "The mandatory structure {0} with the identifier \"{1}\"  is missing in the EDI data.";
	public final static String MINREPEAT_NOT_REACHED = "minRepeat of structure ({0}) is not reached!";
	public final static String MAXREPEAT_OVERRUN = "maxRepeat of structure ({0}) is overrun!";
	public final static String MANDATORY_STRUCTURE_WITHID_BELOW_MINREPEAT = "The mandatory structure {0} with the identifier \"{1}\" "
			+ " has to be repeated min {2} times in the EDI data, found was \"{3}\".";
	public final static String MANDATORY_STRUCTURE_WITHOUTID_MISSING = "The structure {0} {1} is mandatory and is missing in the EDI data.";
	public final static String DYNAMIC_FIELD_WITHOUT_DELIMITER = " Define a delimiter for the data element, it has a dynamic field length.";
	public final static String DE_TOSHORT = "The length of the contents of the data element is to short. "
			+ " the defined minLength is {0}, the found length is {1}";
	public final static String DE_TOLONG = "The length of the contents of the data element is to long. "
			+ " the defined maxLength is {0}, the found length is {1}";

	// EDI-XML OR XML-EDI
	public final static String FIRSTSEGMENT_NOTMANDATORY = "The first segment of the segmentgroup MUST be mandatory.";
	public final static String SEGMENT_NEEDS_DELIMITER = "Segment needs a delimiter because it contains dataelements with dynamic length.";
	public final static String UNEXPECTED_ENDOFRULES = "Unexpected end of formatdescription reached, there is EDI data left:\n"
			+ "Actual position in EDI data: {0} (\"{1}...\")";
	public final static String MINLENGTH_GT_MAXLENGTH = "The defined maxLength of the data element is less then the defined minLength.";
	public final static String IDENTIFIER_NOT_EQUAL = "The identification string of the segment group {0} is not the same as the "
			+ "identification string of its first child element.";
	public final static String WARNING_DE_DELIMITER_MAY_BE_NECESSARY = "Warning: A delimiter is not defined for element {0} but may be necessary.";
	public final static String UNEXPECTED_EOF = "Unexpected end of file found, byte position {0}.";
	public final static String ERROR_READ_TRY = "Attemp to read {0} Bytes of the EDI stream was NOT successfull,"
			+ " only the following bytes were available: {1}.";
	public final static String DELIMITER_REFERENCE_INVALID = "The delimiter reference {0} is invalid. The reference is defined  in the element {1}.";
	public final static String MINREPEAT_GT_MAXREPEAT = "{0}: The defined minRepeat is greater than the defined minRepeat.";
	public final static String HIDDEN_AND_MINREPEAT_GT_ZERO = "{0}: A mandatory element can not be hidden.";
}