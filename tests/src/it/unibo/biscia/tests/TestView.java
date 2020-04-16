package it.unibo.biscia.tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.File;

import org.junit.Test;
import org.junit.runner.RunWith;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;

import it.unibo.biscia.core.Controller;
import it.unibo.biscia.utils.fileio.FileIO;
import it.unibo.biscia.utils.fileio.FileIOImpl;
import it.unibo.biscia.view.managers.AssetManagerDecoratorImpl;
import it.unibo.biscia.view.managers.SoundManager;

/**
 * Automated tests for the View package
 *
 */
@RunWith(GdxTestRunner.class)
public class TestView {
    
    @Test
    public void testAssets() {
        //test if the assets exist
        assertTrue(Gdx.files.internal(".."+File.separator+"core"+File.separator+"assets"+File.separator+SoundManager.EAT.getPath()).exists());
        AssetManagerDecoratorImpl assetManager = new AssetManagerDecoratorImpl();
        //loads the assets to the manager
        assetManager.loadSound(SoundManager.EAT);
        assetManager.finishLoading();
        //the manager successfully loads the assets
        assertTrue(assetManager.isFinished());
        //the manager successfully provide the loaded assets
        assetManager.get(SoundManager.EAT.getPath(), Sound.class);
    }
    
    /**
     * {@link FileIO} test method. It tests all primary functionalities of FileIO API.
     */
    @Test
    public void testFileIO() {
        FileIO fileIO = new FileIOImpl("test");
        //Adding the pair key -> value: "boolean" -> true
        fileIO.add("boolean", true);
        //I get the value of key "boolean" and I actually get a true boolean value
        assertTrue(fileIO.get("boolean", Boolean.class).getSecond());
        //I add "speed"-> COntroller.Speed.SPEED5
        fileIO.add("speed", Controller.Speed.SPEED5);
        //Exception is thrown if I try to get a value of an absent key
        assertThrows(IllegalArgumentException.class, () -> fileIO.get("InvalidKey", Controller.Speed.class).getSecond());
        //I actually get the value SPEED% of the Controller.Speed Enum
        assertEquals(Controller.Speed.SPEED5, fileIO.get("speed", Controller.Speed.class).getSecond());
        //I get a default value even if the key is absent
        assertEquals("ValidValue", fileIO.getOrDefaultValue("InvalidKey", String.class, "ValidValue").getSecond());
        //Writing out the file
        fileIO.build();
        //Check if the file actually exists and is not empty
        File test = new File(System.getProperty("user.home")+File.separator+".prefs"+File.separator+"test");
        assertTrue(test.exists() && test.length() != 0);
    }
}
