/*
 * MIT License
 *
 * Copyright (c) 2020, 2027 Mark Schmieder. All rights reserved.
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

import com.mhschmieder.jcommons.branding.ProductBranding;
import com.mhschmieder.jcommons.lang.StringConstants;
import com.mhschmieder.jcommons.util.ClientProperties;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.time.ZonedDateTime;
import java.util.Formatter;
import java.util.IllegalFormatException;
import java.util.Map;
import java.util.Map.Entry;

public final class LogUtilities {

    /**
     * The default constructor is disabled, as this is a static utilities
     * class.
     */
    private LogUtilities() {
    }

    /**
     * Print critical info about the client, the user and their computer.
     *
     * @param clientProperties The @ClientProperties for system and
     *                         user-specific settings
     * @param productBranding  The @ProductBranding terms approved by Marketing
     * @param cssStylesheet    The name of the CSS Stylesheet used as the
     *                         top-level default
     */
    public static void generateSessionLogHeader( final ClientProperties clientProperties,
                                                 final ProductBranding productBranding,
                                                 final String cssStylesheet ) {
        final StringBuilder sessionLogHeader = new StringBuilder();

        final ZonedDateTime dateTime = ZonedDateTime.now();
        final String timeStamp = dateTime.toString();

        sessionLogHeader.append( productBranding.productReleaseName() );
        sessionLogHeader.append( " - Session Log - " );
        sessionLogHeader.append( timeStamp );
        sessionLogHeader.append( System.lineSeparator() );
        sessionLogHeader.append( System.lineSeparator() );

        try ( final Formatter fmt = new Formatter() ) {
            final String userName
                    = System.getProperty( "user.name" );

            sessionLogHeader.append( "User Name: " );
            sessionLogHeader.append( userName );
            sessionLogHeader.append( System.lineSeparator() );
            sessionLogHeader.append( "User Home Directory: " );
            sessionLogHeader.append( clientProperties.userHomeDirectory );
            sessionLogHeader.append( System.lineSeparator() );

            sessionLogHeader.append( "Operating System: " );
            sessionLogHeader.append( clientProperties.osNameVerbose );

            sessionLogHeader.append( System.lineSeparator() );
            final Runtime rt = Runtime.getRuntime();
            final long free = rt.freeMemory();
            final long total = rt.totalMemory();
            final long used = total - free;
            final long max = rt.maxMemory();
            final double memoryFactor = 1_024.0d * 1_024.0d * 1_024.0d;
            fmt.format( "Memory Free: %.3f Gb", free / memoryFactor );
            fmt.format( System.lineSeparator() );
            fmt.format( "Memory Total: %.3f Gb", //$NON-NLS-1$
                        total / memoryFactor );
            fmt.format( System.lineSeparator() );
            fmt.format( "Memory Used: %.3f Gb", used / memoryFactor );
            fmt.format( System.lineSeparator() );
            fmt.format( "Memory Max: %.3f Gb", max / memoryFactor );
            sessionLogHeader.append( fmt );

            final RuntimeMXBean bean = ManagementFactory.getRuntimeMXBean();
            final Map< String, String > propList = bean.getSystemProperties();
            for ( final Entry< String, String > entry : propList.entrySet() ) {
                switch ( entry.getKey() ) {
                    case "gopherProxySet",
                         "http.nonProxyHosts",
                         "ftp.nonProxyHosts",
                         "socksNonProxyHosts",
                         "user.language" -> {
                        sessionLogHeader.append( System.lineSeparator() );
                        sessionLogHeader.append( entry );
                    }
                    default -> {}
                }
            }
            sessionLogHeader.append( System.lineSeparator() );
            sessionLogHeader.append( "Java Uptime: " );
            sessionLogHeader.append( bean.getUptime() );

            final String javaVersion
                    = System.getProperty( "java.version" );
            final String javaFxVersion
                    = System.getProperty( "javafx.version" );

            sessionLogHeader.append( System.lineSeparator() );
            sessionLogHeader.append( "Java Version: " );
            sessionLogHeader.append( javaVersion );
            sessionLogHeader.append( System.lineSeparator() );
            sessionLogHeader.append( "JavaFX Version: " ); //$NON-NLS-1$
            sessionLogHeader.append( javaFxVersion );
            sessionLogHeader.append( System.lineSeparator() );
        }
        catch ( final SecurityException | IllegalFormatException e ) {
            e.printStackTrace();
        }

        // Log the user agent CSS stylesheet used by the main application.
        sessionLogHeader.append( "JavaFX CSS Stylesheet: " ); //$NON-NLS-1$
        sessionLogHeader.append( cssStylesheet );
        sessionLogHeader.append( System.lineSeparator() );

        System.out.println( sessionLogHeader.toString() );
    }

    /**
     * Returns the full path name of the session log file, after setting it up.
     * <p>
     * Redirects logging away from stdout and stderr to a file.
     *
     * @param sessionLogName File name (sans path) of the session log file.
     * @return full path name of the session log file
     */
    public static String setUpLogging( final String sessionLogName ) {
        // NOTE: The default temporary directory may not be writable.
        String sessionLogFilename = "";
        try {
            final File sessionLogFile = File.createTempFile( sessionLogName,
                                                             ".txt" );

            // During early development, it is best to leave the log file on
            // disc. In a mature application, this file is used instead to
            // refresh a log viewer with export capabilities, either
            // automatically or on demand.
            sessionLogFile.deleteOnExit();

            sessionLogFilename = sessionLogFile.getCanonicalPath();
            redirectLogging( sessionLogFilename );
        }
        catch ( final Exception e ) {
            e.printStackTrace();
        }

        return sessionLogFilename;
    }

    /**
     * Redirects logging away from stdout and stderr to a file.
     *
     * @param sessionLogFileName Full path name of the session log file.
     */
    public static void redirectLogging( final String sessionLogFileName ) {
        // Redirect STDERR and STDOUT to account for legacy use (and third-party
        // library use) of System.err.println(), System.out.println(), and
        // Exception.printStackTrace() -- all of which are now deprecated.
        //
        // Chain a BufferedReader to an InputStreamReader to a FileInputStream,
        // for better performance.
        //
        // NOTE: Using the Logger API causes deadlock on second use, so it is
        //  commented out until we adopt a full Logging Framework. For now, we
        //  simply redirect to a file in the user's default temporary directory.
        //  Also, we can't use try-with-resources as that causes the stream to
        //  close right away vs. staying available for logging.
        //final LogOutputStream sessionLogOutputStream = new LogOutputStream();
        try {
            final FileOutputStream sessionLogOutputStream
                    = new FileOutputStream( sessionLogFileName );
            @SuppressWarnings( "resource" ) final PrintStream stdout
                    = new PrintStream( sessionLogOutputStream, true );
            System.setOut( stdout );
            System.setErr( stdout );
        }
        catch ( final NullPointerException | IOException e ) {
            e.printStackTrace();
        }
    }

    // Load the current Session Log from its on-disc file cache.
    public static String loadSessionLogFromCache( final String sessionLogFilename ) {
        // For efficiency and downstream flexibility, use a string builder.
        final StringBuilder sessionLogStringBuilder = new StringBuilder();

        // Chain a BufferedReader to an InputStreamReader to a FileInputStream,
        // for better performance.
        //
        // NOTE: Using the Logger API causes deadlock on second use, so it is
        //  commented out until we adopt a full Logging Framework. For now, we
        //  simply redirect to a file in the user's default temporary directory.
        // try ( final LogOutputStream sessionLogOutputStream = new
        // LogOutputStream() ) {
        try ( final FileInputStream fileInputStream = new FileInputStream(
                sessionLogFilename );
              final InputStreamReader inputStreamReader = new InputStreamReader(
                      fileInputStream );
              final BufferedReader bufferedReader = new BufferedReader(
                      inputStreamReader ) ) {
            String line;
            while ( ( line = bufferedReader.readLine() ) != null ) {
                // NOTE: Need the new line character as it gets discarded by
                //  the buffered reader.
                sessionLogStringBuilder.append( line );
                sessionLogStringBuilder.append( StringConstants.LINE_SEPARATOR );
            }
        }
        catch ( final NullPointerException | IOException e ) {
            e.printStackTrace();
        }

        return sessionLogStringBuilder.toString();
    }
}
