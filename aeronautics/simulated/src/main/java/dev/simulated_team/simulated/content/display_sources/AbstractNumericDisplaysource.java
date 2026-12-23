package dev.simulated_team.simulated.content.display_sources;

import com.zurrtum.create.content.redstone.displayLink.DisplayLinkContext;
import com.zurrtum.create.content.redstone.displayLink.source.NumericSingleLineDisplaySource;


public abstract class AbstractNumericDisplaysource extends NumericSingleLineDisplaySource implements SelectableDisplaySource {

    public int getWidth() {
        return 100;
    }

    abstract String getKey();

    @Override
    protected String getTranslationKey() {
        return this.getKey();
    }

    @Override
    public boolean allowsLabeling(final DisplayLinkContext displayLinkContext) {
        return true;
    }
}
