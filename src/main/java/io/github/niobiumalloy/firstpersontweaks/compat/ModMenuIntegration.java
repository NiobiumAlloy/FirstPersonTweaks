package io.github.niobiumalloy.firstpersontweaks.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import io.github.niobiumalloy.firstpersontweaks.gui.FirstPersonTweaksConfigScreen;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return FirstPersonTweaksConfigScreen::new;
    }
}