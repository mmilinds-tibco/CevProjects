package com.ceva.eai.bwce.generic.cfw.converter.io;

import java.io.IOException;
import java.io.InputStream;

/**
 * Title:        Quant Portal
 * Description:  TNT Web Portal to EDI interfaces
 * Copyright:    Copyright (c) 2002
 * Company:      TNT Logistics Benelux
 * @author NCL
 * @version 1.0
 */


public class BufferedStreamCharacterIterator implements CharacterIterator {
    private static final int MAX_BUF_LEN = 4098;
    private static final int SHIFT_LEN = 1024;
    private final byte[] buf = new byte[MAX_BUF_LEN];
    private int buf_start = 0;
    private int buf_end = 0;
    private int buf_len = 0;
    private InputStream is;
    
    public BufferedStreamCharacterIterator(InputStream is) {
        this.is = is;
        read_block();
    }
    
    private int fill(byte[] buf, int len) throws IOException {
        int br = 0;
        int off = 0;        
        br = is.read(buf, 0, len);
        off = off + br;        
        while ((is.available() > 0) && (br > 0) && (off < len)) {
            br = is.read(buf, off, len - off);
            off = off + br;
        }        
        return off;
    }
    
    private int read_block() {
        int b_read;        
        try {
            if (buf_end == 0) {
                /* read entire buffer */
                b_read = fill(buf, MAX_BUF_LEN);
                buf_len = b_read;
                buf_end = b_read - 1;
            } else {
                /* shift block */
                byte[] tmp = new byte[SHIFT_LEN];
                b_read = fill(tmp, SHIFT_LEN);                
                if (b_read > 0) {
                    System.arraycopy(buf, b_read, buf, 0, buf_len - b_read);
                    System.arraycopy(tmp, 0, buf, buf_len - b_read, b_read);
                    buf_end = buf_end + b_read;
                    buf_start = buf_start + b_read;
                    buf_len = buf_end - buf_start + 1;
                    
          /* if (buf_len != this.MAX_BUF_LEN)
            System.err.println(Integer.toString(buf_len));*/
                }
            }
        } catch (IOException ioe) {
            throw new StringIndexOutOfBoundsException("Read error");
        }        
        return b_read;
    }
    
    public String substring(int offset, int length) {
        return new String(buf, offset - buf_start, length);
    }
    
    public String substring(int offset) {
        return new String(buf, offset - buf_start, buf_end -
        (offset - buf_start));
    }
    
    public char charAt(int pos) {
        /* determine if we need to read a new block */
        if (pos > buf_end) {
            read_block();
        }        
        /* if character requested in currentbuffer return it */
        if ((pos >= buf_start) && (pos <= buf_end)) {
            return (char) buf[pos - buf_start];
        }        
        /* character requested passed the bounds */
        if ((pos > buf_end) || (pos < buf_start)) {
            throw new StringIndexOutOfBoundsException("Oops, Index out of bounds " +
            Integer.toString(pos) +
            " buf_end " +
            Integer.toString(buf_end) +
            " buf_start " +
            Integer.toString(buf_start));
        }        
        return 0;
    }
    
    public boolean isEnd(int pos) {
        if (pos > buf_end) {
            if (read_block() < 0) {
                return true;
            }
        }        
        return false;
    }
}