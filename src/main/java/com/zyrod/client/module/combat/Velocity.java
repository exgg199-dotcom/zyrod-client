package com.zyrod.client.module.combat;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.ModuleManager;
import com.zyrod.client.module.Setting;

/** Anti-KB: vurulunca / patlamada geri tepmeyi azaltir veya tamamen kaldirir. */
public class Velocity extends Module {
    public final Setting.Number horizontal = add(new Setting.Number("Horizontal%", 0, 0, 100, 5));
    public final Setting.Number vertical = add(new Setting.Number("Vertical%", 0, 0, 100, 5));
    public final Setting.Bool explosions = add(new Setting.Bool("Explosions", true));

    public Velocity() {
        super("Velocity", "Anti-KB: geri tepmeyi engeller", Category.COMBAT);
    }

    public static Velocity active() {
        Velocity v = ModuleManager.INSTANCE.get(Velocity.class);
        return v != null && v.isEnabled() ? v : null;
    }

    public double h() { return horizontal.get() / 100.0; }
    public double v() { return vertical.get() / 100.0; }

    @Override
    public String getInfo() { return String.format("%.0f%% %.0f%%", horizontal.get(), vertical.get()); }
}
