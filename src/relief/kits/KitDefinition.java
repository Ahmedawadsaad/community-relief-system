package relief.kits;

import relief.ReliefRequest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class KitDefinition {
    private String name;
    private ReliefRequest.Type type;
    private List<KitComponent> components;

    public KitDefinition(String name, ReliefRequest.Type type, List<KitComponent> components) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Kit name is required.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Kit type is required.");
        }
        if (components == null || components.isEmpty()) {
            throw new IllegalArgumentException("A kit needs at least one component.");
        }
        this.name = name.trim();
        this.type = type;
        this.components = new ArrayList<>(components);
    }

    public KitDefinition copy(String newName) {
        return new KitDefinition(newName, type, components);
    }

    public KitDefinition withComponent(KitComponent extra) {
        List<KitComponent> list = new ArrayList<>(components);
        list.add(extra);
        return new KitDefinition(name, type, list);
    }

    public String getName() {
        return name;
    }

    public ReliefRequest.Type getType() {
        return type;
    }

    public List<KitComponent> getComponents() {
        return Collections.unmodifiableList(components);
    }

    @Override
    public String toString() {
        return name + " [" + type + "]";
    }
}
