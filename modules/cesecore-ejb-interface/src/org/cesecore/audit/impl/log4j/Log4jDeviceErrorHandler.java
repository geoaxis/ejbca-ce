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
package org.cesecore.audit.impl.log4j;

import org.apache.logging.log4j.core.ErrorHandler;
import org.apache.logging.log4j.core.LogEvent;

/**
 * Wraps a Log4j 2 {@link ErrorHandler} so the audit device can detect that an
 * appender failed to log. After a write, {@link #isOk()} reports (and resets)
 * whether any error path was invoked since the last check.
 */
public class Log4jDeviceErrorHandler implements ErrorHandler {

    private boolean ok = true;

    private final ErrorHandler delegate;

    public Log4jDeviceErrorHandler(final ErrorHandler delegate) {
        this.delegate = delegate;
    }

    /** @return true if no error has been reported since the previous call to this method. */
    public boolean isOk() {
        if (ok) {
            return true;
        }
        ok = true; // reset
        return false;
    }

    @Override
    public void error(final String msg) {
        delegate.error(msg);
        ok = false;
    }

    @Override
    public void error(final String msg, final Throwable t) {
        delegate.error(msg, t);
        ok = false;
    }

    @Override
    public void error(final String msg, final LogEvent event, final Throwable t) {
        delegate.error(msg, event, t);
        ok = false;
    }
}
