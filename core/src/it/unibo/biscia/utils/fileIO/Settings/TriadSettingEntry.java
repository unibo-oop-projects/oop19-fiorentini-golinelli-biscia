package it.unibo.biscia.utils.fileIO.Settings;

public class TriadSettingEntry<Y> {
    private final String name;
    private final Class<Y> classType;
    private final Y value;

    public TriadSettingEntry(final String name, final Class<Y> classType, final Y value) {
        super();
        this.name = name;
        this.classType = classType;
        this.value = value;
    }

    public final String getName() {
        return name;
    }

    public final Class<Y> getClassType() {
        return classType;
    }

    public final Y getValue() {
        return value;
    }

    @Override
    public final int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((classType == null) ? 0 : classType.hashCode());
        result = prime * result + ((name == null) ? 0 : name.hashCode());
        result = prime * result + ((value == null) ? 0 : value.hashCode());
        return result;
    }

    @Override
    public final boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        TriadSettingEntry other = (TriadSettingEntry) obj;
        if (classType == null) {
            if (other.classType != null) {
                return false;
            }
        } else if (!classType.equals(other.classType)) {
            return false;
        }
        if (name == null) {
            if (other.name != null) {
                return false;
            }
        } else if (!name.equals(other.name)) {
            return false;
        }
        if (value == null) {
            if (other.value != null) {
                return false;
            }
        } else if (!value.equals(other.value)) {
            return false;
        }
        return true;
    }

}
