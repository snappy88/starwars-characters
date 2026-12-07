package com.liminalarc.starwars;

import java.util.List;

public interface AttributeInformationProvider {
    List<AttributeField> getInformation(String link);
}
