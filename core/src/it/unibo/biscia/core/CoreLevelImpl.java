package it.unibo.biscia.core;

import java.util.List;

class CoreLevelImpl extends CoreLevelAbstract {

    protected CoreLevelImpl(final int cols, final int rows) {
        super(cols, rows);
    }

    protected CoreLevelImpl(final int cols, final int rows, final List<Entity> entities) {
        super(cols, rows, entities);
    }

}
