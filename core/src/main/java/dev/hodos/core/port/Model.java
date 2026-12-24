package dev.hodos.core.port;

import dev.hodos.core.nav.Conversation;
import dev.hodos.core.nav.ModelException;
import dev.hodos.core.nav.Turn;
import java.time.Duration;

/**
 * One language model, reached through the driver the configuration names. Given a conversation, the
 * tools it may call and the time the run has left, it returns its next turn: its text, the tool
 * calls it asks for, and the input and output tokens its driver reports, zero when the driver
 * reports none. A model that cannot answer, or does not within that time, throws a {@link
 * ModelException} naming the cause, never a credential.
 */
@FunctionalInterface
public interface Model {

  Turn next(Conversation conversation, Duration within);
}
