/*************************************************************************
 *                                                                       *
 *  CESeCore: CE Security Core                                           *
 *                                                                       *
 *  This software is free software; you can redistribute it and/or       *
 *  modify it under the terms of the GNU Lesser General Public           *
 *  License as published by the Free Software Foundation; either         *
 *  version 2.1 of the License, or any later version.                    *
 *                                                                       *
 *  See terms of license at gnu.org.                                     *
 *                                                                       *
 *************************************************************************/

package org.cesecore.util.log;

import java.io.PrintStream;
import java.io.Serializable;
import java.util.Date;

import org.apache.logging.log4j.core.ErrorHandler;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.config.Node;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.config.plugins.PluginFactory;

/**
 * Error handler used by file-based audit appenders. The static
 * {@link #hasFailedSince(Date)} surface is consumed by the OCSP healthcheck
 * (see {@code OcspResponseGeneratorSessionBean}) to detect that a write to the
 * audit log has failed since a given point in time. Repeated failures are
 * deduplicated to avoid filling stderr.
 *
 * <p>Wired into a Log4j 2 appender either declaratively in {@code log4j2.xml}
 * via this plugin's name, or programmatically with
 * {@code AbstractAppender#setHandler(ErrorHandler)}.
 */
@Plugin(name = "ProbableErrorHandler", category = Node.CATEGORY, elementType = "errorHandler", printObject = true)
public class ProbableErrorHandler implements ErrorHandler, Serializable {

    private static final long serialVersionUID = 1L;

    private static final String ERROR_PREFIX = "log4j error: ";

    private static volatile Date lastFailure = null;

    private static final PrintStream OUTPUT = System.err;

    private boolean firstTime = true;

    @PluginFactory
    public static ProbableErrorHandler createHandler() {
        return new ProbableErrorHandler();
    }

    @Override
    public void error(final String msg) {
        report(msg, null);
    }

    @Override
    public void error(final String msg, final Throwable t) {
        report(msg, t);
    }

    @Override
    public void error(final String msg, final LogEvent event, final Throwable t) {
        report(msg, t);
    }

    private void report(final String msg, final Throwable t) {
        if (firstTime) {
            OUTPUT.println(ERROR_PREFIX + msg);
            if (t != null) {
                t.printStackTrace(OUTPUT);
            }
            firstTime = false;
        }
        lastFailure = new Date();
    }

    /**
     * @param date see if an error happened later than this date
     * @return true if a logging failure has been recorded after {@code date},
     *         false if logging is fine.
     */
    public static boolean hasFailedSince(final Date date) {
        return lastFailure != null && lastFailure.after(date);
    }
}
