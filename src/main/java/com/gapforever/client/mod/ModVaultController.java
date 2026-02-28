package com.gapforever.client.mod;

import com.gapforever.client.domain.ModVersionBean;
import com.gapforever.client.domain.ModVersionBean.ModType;
import com.gapforever.client.fx.JavaFxUtil;
import com.gapforever.client.fx.PlatformService;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.main.event.NavigateEvent;
import com.gapforever.client.main.event.OpenModVaultEvent;
import com.gapforever.client.mod.event.ModUploadedEvent;
import com.gapforever.client.notification.NotificationService;
import com.gapforever.client.preferences.PreferencesService;
import com.gapforever.client.query.SearchablePropertyMappings;
import com.gapforever.client.reporting.ReportingService;
import com.gapforever.client.theme.UiService;
import com.gapforever.client.ui.dialog.Dialog;
import com.gapforever.client.vault.VaultEntityController;
import com.gapforever.client.vault.search.SearchController.SearchConfig;
import com.google.common.eventbus.EventBus;
import com.google.common.eventbus.Subscribe;
import javafx.scene.Node;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Slf4j
public class ModVaultController extends VaultEntityController<ModVersionBean> {

  private final ModService modService;
  private final EventBus eventBus;
  private final PlatformService platformService;

  private ModDetailController modDetailController;
  private Integer recommendedShowRoomPageCount;

  public ModVaultController(ModService modService, I18n i18n, EventBus eventBus, PreferencesService preferencesService,
                               UiService uiService, NotificationService notificationService, ReportingService reportingService,
                            PlatformService platformService) {
    super(uiService, notificationService, i18n, preferencesService, reportingService);
    this.eventBus = eventBus;
    this.modService = modService;
    this.platformService = platformService;
  }

  @Override
  public void initialize() {
    super.initialize();
    JavaFxUtil.fixScrollSpeed(scrollPane);

    eventBus.register(this);

    manageVaultButton.setVisible(true);
    manageVaultButton.setText(i18n.get("modVault.manageMods"));
    modService.getRecommendedModPageCount(TOP_ELEMENT_COUNT).thenAccept(pageCount -> recommendedShowRoomPageCount = pageCount);
  }

  @Override
  protected void onDisplayDetails(ModVersionBean modVersion) {
    JavaFxUtil.runLater(() -> {
      modDetailController.setModVersion(modVersion);
      modDetailController.getRoot().setVisible(true);
      modDetailController.getRoot().requestFocus();
    });
  }

  protected void setSupplier(SearchConfig searchConfig) {
    switch (searchType) {
      case SEARCH -> currentSupplier = modService.findByQueryWithPageCount(searchConfig, pageSize, pagination.getCurrentPageIndex() + 1);
      case NEWEST -> currentSupplier = modService.getNewestModsWithPageCount(pageSize, pagination.getCurrentPageIndex() + 1);
      case HIGHEST_RATED -> currentSupplier = modService.getHighestRatedModsWithPageCount(pageSize, pagination.getCurrentPageIndex() + 1);
      case HIGHEST_RATED_UI -> currentSupplier = modService.getHighestRatedUiModsWithPageCount(pageSize, pagination.getCurrentPageIndex() + 1);
      case RECOMMENDED -> currentSupplier = modService.getRecommendedModsWithPageCount(pageSize, pagination.getCurrentPageIndex() + 1);
    }
  }

  protected Node getEntityCard(ModVersionBean modVersion) {
    ModCardController controller = uiService.loadFxml("theme/vault/mod/mod_card.fxml");
    controller.setModVersion(modVersion);
    controller.setOnOpenDetailListener(this::onDisplayDetails);
    return controller.getRoot();
  }

  @Override
  protected List<ShowRoomCategory> getShowRoomCategories() {
    int recommendedPage;
    if (recommendedShowRoomPageCount != null && recommendedShowRoomPageCount > 0) {
      recommendedPage = new Random().nextInt(recommendedShowRoomPageCount) + 1;
    } else {
      recommendedPage = 1;
    }

    return Arrays.asList(
        new ShowRoomCategory(() -> modService.getRecommendedModsWithPageCount(TOP_ELEMENT_COUNT, recommendedPage), SearchType.RECOMMENDED, "modVault.recommended"),
        new ShowRoomCategory(() -> modService.getHighestRatedModsWithPageCount(TOP_ELEMENT_COUNT, 1), SearchType.HIGHEST_RATED, "modVault.highestRated"),
        new ShowRoomCategory(() -> modService.getHighestRatedUiModsWithPageCount(TOP_ELEMENT_COUNT, 1), SearchType.HIGHEST_RATED_UI, "modVault.highestRatedUiMods"),
        new ShowRoomCategory(() -> modService.getNewestModsWithPageCount(TOP_ELEMENT_COUNT, 1), SearchType.NEWEST, "modVault.newestMods")
    );
  }

  public void onUploadButtonClicked() {
    platformService.askForPath(i18n.get("modVault.upload.chooseDirectory"), preferencesService.getPreferences().getForgedAlliance().getModsDirectory())
        .ifPresent(this::openUploadWindow);
  }

  @Override
  protected void onManageVaultButtonClicked() {
    ModManagerController modManagerController = uiService.loadFxml("theme/mod_manager.fxml");
    Dialog dialog = uiService.showInDialog(vaultRoot, modManagerController.getRoot(), i18n.get("modVault.modManager"));
    dialog.setOnDialogClosed(event -> modManagerController.apply());
    modManagerController.setOnCloseButtonClickedListener(dialog::close);
  }

  @Override
  protected Node getDetailView() {
    modDetailController = uiService.loadFxml("theme/vault/mod/mod_detail.fxml");
    return modDetailController.getRoot();
  }

  protected void initSearchController() {
    searchController.setRootType(com.faforever.commons.api.dto.Mod.class);
    searchController.setSearchableProperties(SearchablePropertyMappings.MOD_PROPERTY_MAPPING);
    searchController.setSortConfig(preferencesService.getPreferences().getVault().mapSortConfigProperty());
    searchController.setOnlyShowLastYearCheckBoxVisible(false);
    searchController.setVaultRoot(vaultRoot);
    searchController.setSavedQueries(preferencesService.getPreferences().getVault().getSavedModQueries());

    searchController.addTextFilter("displayName", i18n.get("mod.displayName"), false);
    searchController.addTextFilter("author", i18n.get("mod.author"), false);
    searchController.addDateRangeFilter("latestVersion.updateTime", i18n.get("mod.uploadedDateTime"), 0);

    searchController.addBinaryFilter("latestVersion.type", i18n.get("mod.type"),
        ModType.UI.toString(), ModType.SIM.toString(), i18n.get("modType.ui"), i18n.get("modType.sim"));
    searchController.addToggleFilter("latestVersion.ranked", i18n.get("mod.onlyRanked"), "true");
  }

  @Override
  protected Class<? extends NavigateEvent> getDefaultNavigateEvent() {
    return OpenModVaultEvent.class;
  }

  @Override
  protected void handleSpecialNavigateEvent(NavigateEvent navigateEvent) {
    log.warn("No such NavigateEvent for this Controller: {}", navigateEvent.getClass());
  }

  private void openUploadWindow(Path path) {
    ModUploadController modUploadController = uiService.loadFxml("theme/vault/mod/mod_upload.fxml");
    modUploadController.setModPath(path);

    Node root = modUploadController.getRoot();
    Dialog dialog = uiService.showInDialog(vaultRoot, root, i18n.get("modVault.upload.title"));
    modUploadController.setOnCancelButtonClickedListener(dialog::close);
  }

  @Subscribe
  public void onModUploaded(ModUploadedEvent event) {
    onRefreshButtonClicked();
  }
}
