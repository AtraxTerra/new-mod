package com.minecolonies;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Collects all warnings and errors logged until it is stopped.
 */
class LogProblems extends AbstractAppender
{
    private final List<String> problems = new CopyOnWriteArrayList<>();

    LogProblems()
    {
        super("problems", null, null, true, Property.EMPTY_ARRAY);
        start();
        ((Logger) LogManager.getRootLogger()).addAppender(this);
    }

    @Override
    public void append(final LogEvent event)
    {
        if (event.getLevel().isMoreSpecificThan(Level.WARN))
        {
            problems.add(event.getLevel() + " " + event.getLoggerName() + ": " + event.getMessage().getFormattedMessage()
                + (event.getThrown() == null ? "" : " / " + event.getThrown()));
        }
    }

    List<String> finish()
    {
        ((Logger) LogManager.getRootLogger()).removeAppender(this);
        return List.copyOf(problems);
    }
}
