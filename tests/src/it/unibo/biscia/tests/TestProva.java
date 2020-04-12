package it.unibo.biscia.tests;

import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;

import com.badlogic.gdx.Gdx;

@RunWith(GdxTestRunner.class)
public class TestProva {
    
    @Test
    public void test1() {
        assertTrue(true);
    }
    
    @Test
    public void badlogicLogoFileExists() {
            assertTrue(Gdx.files.internal("../core/assets/badlogic.jpg").exists());
    }
}
