package it.unibo.biscia.utils.fileIO.Settings;

import it.unibo.biscia.core.Controller;
import it.unibo.biscia.utils.Pair;
import it.unibo.biscia.utils.fileIO.FileIOImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SettingsIOImpl extends FileIOImpl implements SettingsIO {

    private final List<TriadSettingEntry<?>> settingsProto = new ArrayList<>() {
        private static final long serialVersionUID = -8222397824425405332L;
        {
            this.add(new TriadSettingEntry<Integer>("Players", Integer.class, 1));
            this.add(new TriadSettingEntry<String>("Name player1", String.class, "AAA"));
            this.add(new TriadSettingEntry<String>("Name player2", String.class, "AAA"));
            this.add(new TriadSettingEntry<Controller.Speed>("Initial speed", Controller.Speed.class,
                    Controller.Speed.SPEED1));
            this.add(new TriadSettingEntry<Boolean>("Increasing speed", Boolean.class, false));
            this.add(new TriadSettingEntry<Boolean>("Music", Boolean.class, true));
            this.add(new TriadSettingEntry<Boolean>("Sounds", Boolean.class, true));
        }
    };

    public SettingsIOImpl() {
        super("settings");
    }

    public final List<Pair<String, ?>> getSettings() {
        return settingsProto.stream().map(t -> getOrDefaultValue(t.getName(), t.getClassType(), t.getValue()));
    }

    @Override
    public void addSettings(final Map<String, ?> settings) {

    }

}
