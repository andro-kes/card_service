package card.processor.handlers;

import card.library.enums.Actions;

public record TaskKey(
        String taskName,
        Actions action
) { }


