package com.gapforever.client.mapstruct;

import com.gapforever.client.domain.FeaturedModBean;
import com.gapforever.client.domain.ModVersionBean.ModType;
import com.faforever.commons.api.dto.FeaturedMod;
import org.mapstruct.Context;
import org.mapstruct.Mapper;

@Mapper(imports = ModType.class, config = MapperConfiguration.class)
public interface FeaturedModMapper {
    FeaturedModBean map(FeaturedMod dto, @Context CycleAvoidingMappingContext context);

    FeaturedMod map(FeaturedModBean bean, @Context CycleAvoidingMappingContext context);


}
