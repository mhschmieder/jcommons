/*
 * MIT License
 *
 * Copyright (c) 2026, 2027 Mark Schmieder. All rights reserved.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 *
 * This file is part of the jcommons Library
 *
 * You should have received a copy of the MIT License along with the jcommons
 * Library. If not, see <https://opensource.org/licenses/MIT>.
 *
 * Project: https://github.com/mhschmieder/jcommons
 */
package com.mhschmieder.jcommons.io;

import com.mhschmieder.jcommons.lang.CharConstants;
import com.mhschmieder.jcommons.lang.StringConstants;
import org.slf4j.Logger;
import org.slf4j.event.Level;

import java.io.IOException;
import java.io.OutputStream;

public class LoggerOutputStream extends OutputStream {

    private final Logger logger;
    private final Level level;
    private final StringBuilder buffer;

    public LoggerOutputStream( final Logger pLogger,
                               final Level pLevel ) {
        // Always call the superclass constructor first!
        super();

        logger = pLogger;
        level = pLevel;

        buffer = new StringBuilder();
    }

    @Override
    public final void write( final int bufferedChar ) throws IOException {
        // When a newline character is encountered, flush the buffered line.
        // Ignore carriage return as Windows may send CR+LF. Print otherwise.
        if ( bufferedChar == CharConstants.LF ) {
            flushBuffer();
        } else if ( bufferedChar != CharConstants.CR ) {
            buffer.append( ( char ) bufferedChar );
        }
    }

    private void flushBuffer() {
        if ( buffer.isEmpty() ) {
            return;
        }

        String msg = buffer.toString();
        buffer.setLength( 0 );

        // strip trailing newline(s) if System.out already added them
        while ( msg.endsWith( StringConstants.LF )
                || msg.endsWith( StringConstants.CR ) ) {
            msg = msg.substring( 0, msg.length() - 1 );
        }

        switch ( level ) {
            case ERROR -> logger.error( msg );
            case WARN  -> logger.warn( msg );
            case INFO  -> logger.info( msg );
            case DEBUG -> logger.debug( msg );
            case TRACE -> logger.trace( msg );
        }
    }

    @Override
    public final void flush() {
        flushBuffer();
    }
}
