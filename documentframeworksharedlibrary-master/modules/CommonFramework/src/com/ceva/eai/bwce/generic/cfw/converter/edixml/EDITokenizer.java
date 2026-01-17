/*
 * Class to get Tokens of a given EDI buffer. The Tokenizer will overrun
 * escaped characters but will NOT transform special characters into their XML pendant,
 * e.g. "&" into "&amp;".
 *
 * formatted with JxBeauty (c) johann.langhofer@nextra.at
 */
package com.ceva.eai.bwce.generic.cfw.converter.edixml;

import org.xml.sax.Locator;
import org.xml.sax.SAXParseException;

import com.ceva.eai.bwce.generic.cfw.converter.io.CharacterIterator;

public class EDITokenizer implements Locator {

    /**Last used delimiter to derive structures or fields*/
    protected String lastDelimiter = "";
    /**Default escape character, this could be overwritten using the
     * setEscapeCharacter method
     */
    protected char escChar = '\0';
    /**Tokenizer's position*/
    protected int pos = 0;
    /**Buffer to store the edi data*/
	protected CharacterIterator buffer = null;
    /**IdentifierLength to identify segments and segmentGroups, overwrite
     * the setting with {@link #setMaxIdentifierLength}.
     */
    protected int identifierLength = 50;

    /** Creates new EDITokenizer
     * @param buffer buffer that includes the data
     */
    public EDITokenizer(CharacterIterator buffer) {
        this.buffer = buffer;
    }

    /**Sets the escape character for the tokenizer . The default is '?'.*/
    public void setEscapeCharacter(char escChar) {
        this.escChar = escChar;
        //System.out.println("EDITOKENIZER: escape set to:" + escChar);
    }

    /**Returns a String at the actual byte position of the edi data buffer
     *@param length length of the string to return
     */
    public String getString(int length) {
        if (this.buffer.isEnd(this.pos + length)) {
            return (this.buffer.substring(this.pos));
        }
        return (this.buffer.substring(this.pos, length));
    }

    /**Returns the next identifier of the given buffer. The length of the
     * returnString is the same as the given identifier length.
     */
    public String getIdentifier() throws SAXParseException {
        if (this.buffer.isEnd(this.pos + this.identifierLength)) {
            throw new SAXParseException("Unexpected end of file found", this);
        }
        return (this.buffer.substring(pos, this.identifierLength));
    }

    /**Sets the max identifier length that is used by the format description
     * @param length Length to set
     */
    public void setMaxIdentifierLength(int length) {
        this.identifierLength = length;
    }

    public int getMaxIdentifierLength() {
        return this.identifierLength;
    }

    /** Returns whether a delimiter was reached at a specified location
     **/
    protected boolean reachedDelimiter(String delimiter, int position) {
        if (delimiter != null && delimiter.length() != 0) {
            if (delimiter.length() == 1) {
                return (!this.buffer.isEnd(position)
                        && (this.buffer.charAt(position) == (byte) delimiter.charAt(0)));
            } else {
                return ((!this.buffer.isEnd(position + delimiter.length() - 1))
                        && (this.buffer.substring(position, delimiter.length()).equals(delimiter)));
            }
        } else {
            return false;
        }
    }

    /**Returns the value with the given length of the stream. The internal position
     * will be set
     * @param length Length of the value to get
     * @param parentDelimiter Delimiter of the parent element of the actual node
     * @param parentParentDelimiter Delimiter of the parents parent element of the actual node
     */
    public String getValue(int length, String delimiter, String parentDelimiter,
            String parentParentDelimiter)
            throws SAXParseException {
        this.lastDelimiter = "";
        //length extends the file length
        if (this.buffer.isEnd(this.pos + length)) {
            throw new SAXParseException("Unexpected end of file found", this);
        }
        String value = this.buffer.substring(this.pos, length);
        this.pos += length;
        if (reachedDelimiter(delimiter, this.pos)) {
            this.pos += delimiter.length();
            this.lastDelimiter = delimiter;
        }
        if (reachedDelimiter(parentDelimiter, this.pos)) {
            this.pos += parentDelimiter.length();
            this.lastDelimiter = parentDelimiter;
        }
        if (reachedDelimiter(parentParentDelimiter, this.pos)) {
            this.pos += parentParentDelimiter.length();
            this.lastDelimiter = parentParentDelimiter;
        }
        return value;
    }

    /**Returns the value that is derived by the given delimter. It uses
     * the defined escape character
     * @param delimiter Delimiter to derive the field
     * @param parentDelimiter Delimiter to end the structure
     * @param parentParentDelimtier Delimiter to end the structure, ignore this
     * if its length is 0.
     */
    public String getValue(String delimiter, String parentDelimiter, String parentParentDelimiter) {
        int i = this.pos;
        //create new returnBuffer
        StringBuilder bufferDynamic = new StringBuilder();
        while (true) {
            //running over the buffers end
            if (this.buffer.isEnd(i)) {
                this.pos = i;
                break;
            }
            //if escapecharacter was defined and
            //found escape character: add next character and move to next next character
            if ((this.escChar != '\0') && (this.buffer.charAt(i) == this.escChar)) {
                //System.out.println("EDITOKENIZER: found escape :" + escChar + " at " + i);

                i++;
                if (this.buffer.isEnd(i)) {
                    this.pos = i;
                    break;
                }
                //add the escaped character
                bufferDynamic.append(this.buffer.charAt(i));
                //move to next character
                i++;
                if (this.buffer.isEnd(i)) {
                    this.pos = i;
                    break;
                }
                continue;
            }
            boolean end = false;
            if (reachedDelimiter(delimiter, i)) {
                //set new position, jump over delimiter
                this.pos = i + delimiter.length();
                this.lastDelimiter = delimiter;
                end = true;
            }
            if (reachedDelimiter(parentDelimiter, i)) {
                //set new position, jump over delimiter
                this.pos = i + parentDelimiter.length();
                this.lastDelimiter = parentDelimiter;
                end = true;
            }
            if (reachedDelimiter(parentParentDelimiter, i)) {
                //set new position, jump over delimiter
                this.pos = i + parentParentDelimiter.length();
                this.lastDelimiter = parentParentDelimiter;
                end = true;
            }
            if (end) {
                break;
            }
            bufferDynamic.append(this.buffer.charAt(i));
            i++;
        }
        return (bufferDynamic.toString());
    }

    /**Returns the value that is derived by the given delimiter or maxLength
     * is reached. It uses the defined escape character
     * @param delimiter Delimiter to derive the field
     * @param parentDelimiter Delimiter to end the structure
     * @param parentParentDelimtier Delimiter to end the structure, ignore this
     * if its length is 0.
     */
    public String getLooseValue(int maxLength, String delimiter, String parentDelimiter, String parentParentDelimiter) {
        int i = this.pos;
        //System.out.println("GetLooseValue maxlength:" + maxLength + " delimiter:" + delimiter + " parentDelimiter:" + parentDelimiter + " parentParentDelimiter:"+ parentParentDelimiter);
        //create new returnBuffer
        StringBuilder bufferDynamic = new StringBuilder();
        while (true) {
            //running over the buffers end
            if (this.buffer.isEnd(i)) {
                this.pos = i;
                break;
            }
            //if escapecharacter was defined and
            //found escape character: add next character and move to next next character
            if ((this.escChar != '\0') && (this.buffer.charAt(i) == this.escChar)) {
                //System.out.println("EDITOKENIZER: found escape :" + escChar + " at " + i);

                i++;
                if (this.buffer.isEnd(i)) {
                    this.pos = i;
                    break;
                }
                //add the escaped character
                bufferDynamic.append(this.buffer.charAt(i));
                //move to next character
                i++;
                if (this.buffer.isEnd(i)) {
                    this.pos = i;
                    break;
                }
                continue;
            }
            boolean end = false;
            if (reachedDelimiter(delimiter, i)) {
                //set new position, jump over delimiter
                this.pos = i + delimiter.length();
                this.lastDelimiter = delimiter;
                //System.out.println("Reached delimiter:" + delimiter);
                end = true;
            }
            if (reachedDelimiter(parentDelimiter, i)) {
                //set new position, jump over delimiter
                this.pos = i + parentDelimiter.length();
                this.lastDelimiter = parentDelimiter;
                //System.out.println("Reached delimiter:" + parentDelimiter);
                end = true;
            }
            if (reachedDelimiter(parentParentDelimiter, i)) {
                //set new position, jump over delimiter
                this.pos = i + parentParentDelimiter.length();
                this.lastDelimiter = parentParentDelimiter;
                //System.out.println("Reached delimiter:" + parentParentDelimiter);                
                end = true;
            }
            if (bufferDynamic.length() >= maxLength) {
                this.pos = i;
                end = true;
            }
            if (end) {
                break;
            }
            bufferDynamic.append(this.buffer.charAt(i));
            i++;
        }
        return (bufferDynamic.toString());
    }

    /**Indicates if more data is available or not
     */
    public boolean endOfData() {
        return this.buffer.isEnd(pos);
    }

    public boolean hasNewIdentifier() {
        return !this.buffer.isEnd(this.pos + this.identifierLength);
    }

    /**Returns the last used delimiter*/
    public String getLastDelimiter() {
        return (this.lastDelimiter);
    }

    /**Returns the actual byte position in the stream of the buffer
     */
    public int getPos() {
        return (this.pos);
    }

    /* Locator interface */
    @Override
    public String getPublicId() {
        return null;
    }

    @Override
    public String getSystemId() {
        return null;
    }

    @Override
    public int getLineNumber() {
        return 0;
    }

    @Override
    public int getColumnNumber() {
        return this.pos;
    }
}
