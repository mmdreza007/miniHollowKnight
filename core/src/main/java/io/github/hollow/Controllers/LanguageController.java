package io.github.hollow.Controllers;

import io.github.hollow.models.AppModel;
import io.github.hollow.models.enums.Languages;
import io.github.hollow.models.enums.Texts;

public class LanguageController {
    public String getText(String id) {
        for(Texts text : Texts.values())
            if(text.getId().equals(id))
                return text.getTextInLanguage(AppModel.getInstance().getCurrentLanguage().getId());
        return "NOT FOUND";
    }
}
