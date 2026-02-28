package com.gapforever.client.preferences;

import com.gapforever.client.builders.PreferencesBuilder;
import com.gapforever.client.config.ClientProperties;
import com.gapforever.client.os.OperatingSystem;
import com.gapforever.client.serialization.ColorMixin;
import com.gapforever.client.serialization.FactionMixin;
import com.gapforever.client.serialization.PathDeserializer;
import com.gapforever.client.serialization.PathSerializer;
import com.gapforever.client.serialization.SimpleListPropertyInstantiator;
import com.gapforever.client.serialization.SimpleMapPropertyInstantiator;
import com.gapforever.client.serialization.SimpleSetPropertyInstantiator;
import com.gapforever.client.test.ServiceTest;
import com.faforever.commons.api.dto.Faction;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.type.TypeFactory;
import javafx.beans.property.ListProperty;
import javafx.beans.property.MapProperty;
import javafx.beans.property.SetProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.beans.property.SimpleMapProperty;
import javafx.beans.property.SimpleSetProperty;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;
import javafx.collections.ObservableSet;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Spy;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

public class PreferencesServiceTest extends ServiceTest {


  private PreferencesService instance;

  @Mock
  private OperatingSystem operatingSystem;
  @Spy
  private ClientProperties clientProperties = new ClientProperties();
  private ObjectMapper objectMapper;

  @BeforeEach
  public void setUp() throws Exception {
    when(operatingSystem.getPreferencesDirectory()).thenReturn(Path.of("."));
    instance = new PreferencesService(operatingSystem, clientProperties);

    objectMapper = new ObjectMapper()
        .setSerializationInclusion(Include.NON_EMPTY)
        .enable(SerializationFeature.INDENT_OUTPUT)
        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
        .addMixIn(Color.class, ColorMixin.class)
        .addMixIn(Faction.class, FactionMixin.class);

    TypeFactory typeFactory = objectMapper.getTypeFactory();

    Module preferencesModule = new SimpleModule()
        .addSerializer(Path.class, new PathSerializer())
        .addDeserializer(Path.class, new PathDeserializer())
        .addValueInstantiator(SimpleMapProperty.class, new SimpleMapPropertyInstantiator(objectMapper.getDeserializationConfig(), typeFactory.constructType(SimpleMapProperty.class)))
        .addValueInstantiator(SimpleListProperty.class, new SimpleListPropertyInstantiator(objectMapper.getDeserializationConfig(), typeFactory.constructType(SimpleListProperty.class)))
        .addValueInstantiator(SimpleSetProperty.class, new SimpleSetPropertyInstantiator(objectMapper.getDeserializationConfig(), typeFactory.constructType(SimpleSetProperty.class)))
        .addAbstractTypeMapping(ObservableMap.class, SimpleMapProperty.class)
        .addAbstractTypeMapping(ObservableList.class, SimpleListProperty.class)
        .addAbstractTypeMapping(ObservableSet.class, SimpleSetProperty.class)
        .addAbstractTypeMapping(MapProperty.class, SimpleMapProperty.class)
        .addAbstractTypeMapping(ListProperty.class, SimpleListProperty.class)
        .addAbstractTypeMapping(SetProperty.class, SimpleSetProperty.class);

    objectMapper.registerModule(preferencesModule);
  }

  @Test
  public void testPreferencesSerializable() throws Exception {
    Preferences preferences = PreferencesBuilder.create().defaultValues().get();
    assertDoesNotThrow(() -> objectMapper.readValue(objectMapper.writeValueAsString(preferences), Preferences.class));
  }

  @Test
  public void testIsVaultBasePathInvalidForAscii() {
    instance.getPreferences().getForgedAlliance().setVaultBaseDirectory(Path.of("C:\\User\\test"));
    assertFalse(instance.isVaultBasePathInvalidForAscii());

    instance.getPreferences().getForgedAlliance().setVaultBaseDirectory(Path.of("C:\\Юзер\\test"));
    assertTrue(instance.isVaultBasePathInvalidForAscii());
  }
}
