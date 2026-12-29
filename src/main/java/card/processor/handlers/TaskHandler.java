package card.processor.handlers;

import card.library.events.CreateCardEvent;

public interface TaskHandler {
    public TaskKey getTaskKey();
    public void execute(CreateCardEvent event);
}
