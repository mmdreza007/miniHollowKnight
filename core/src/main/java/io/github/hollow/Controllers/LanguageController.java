package io.github.hollow.Controllers;

import io.github.hollow.models.AppModel;
import io.github.hollow.models.enums.Text;

public class LanguageController {
    public static String getText(String id) {
        for(Text text : Text.values())
            if(text.getId().equals(id))
                return text.getTextInLanguage(AppModel.getInstance().getCurrentLanguage().getId());
        return "NOT FOUND";
    }
}
