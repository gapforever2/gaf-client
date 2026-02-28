package com.gapforever.client.chat;

import com.gapforever.client.audio.AudioService;
import com.gapforever.client.avatar.AvatarService;
import com.gapforever.client.chat.emoticons.EmoticonService;
import com.gapforever.client.chat.event.UnreadPrivateMessageEvent;
import com.gapforever.client.domain.AvatarBean;
import com.gapforever.client.domain.PlayerBean;
import com.gapforever.client.fx.JavaFxUtil;
import com.gapforever.client.fx.WebViewConfigurer;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.notification.NotificationService;
import com.gapforever.client.player.CountryFlagService;
import com.gapforever.client.player.PlayerService;
import com.gapforever.client.player.PrivatePlayerInfoController;
import com.gapforever.client.preferences.ChatPrefs;
import com.gapforever.client.preferences.PreferencesService;
import com.gapforever.client.reporting.ReportingService;
import com.gapforever.client.theme.UiService;
import com.gapforever.client.uploader.ImageUploadService;
import com.gapforever.client.user.UserService;
import com.gapforever.client.util.TimeService;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.eventbus.EventBus;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.event.Event;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TextInputControl;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.web.WebView;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.time.Instant;
import java.util.Optional;

import static com.gapforever.client.player.SocialStatus.FOE;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class PrivateChatTabController extends AbstractChatTabController {

  private final AvatarService avatarService;

  public Tab privateChatTabRoot;
  public ImageView avatarImageView;
  public Region defaultIconImageView;
  public WebView messagesWebView;
  public TextInputControl messageTextField;
  public PrivatePlayerInfoController privatePlayerInfoController;
  public ScrollPane gameDetailScrollPane;

  private boolean userOffline;
  private final ChangeListener<AvatarBean> avatarPropertyListener = (observable, oldValue, newValue) -> updateAvatarInTab(newValue);

  @Inject
  // TODO cut dependencies
  public PrivateChatTabController(UserService userService,
                                  PreferencesService preferencesService,
                                  PlayerService playerService,
                                  TimeService timeService,
                                  I18n i18n,
                                  ImageUploadService imageUploadService,
                                  NotificationService notificationService,
                                  ReportingService reportingService,
                                  UiService uiService,
                                  EventBus eventBus,
                                  AudioService audioService,
                                  ChatService chatService,
                                  WebViewConfigurer webViewConfigurer,
                                  CountryFlagService countryFlagService,
                                  ChatUserService chatUserService, EmoticonService emoticonService,
                                  AvatarService avatarService) {
    super(webViewConfigurer, userService, chatService, preferencesService, playerService, audioService,
        timeService, i18n, imageUploadService, notificationService, reportingService, uiService,
        eventBus, countryFlagService, chatUserService, emoticonService);
    this.avatarService = avatarService;
  }


  boolean isUserOffline() {
    return userOffline;
  }

  @Override
  public Tab getRoot() {
    return privateChatTabRoot;
  }

  @Override
  public void setReceiver(String username) {
    super.setReceiver(username);
    privateChatTabRoot.setId(username);
    privateChatTabRoot.setText(username);
    playerService.getPlayerByNameIfOnline(username).ifPresent(player ->
        JavaFxUtil.addAndTriggerListener(player.avatarProperty(), new WeakChangeListener<>(avatarPropertyListener)));
    ChatChannelUser chatUser = chatService.getOrCreateChatUser(username, username, false);
    privatePlayerInfoController.setChatUser(chatUser);
  }

  @Override
  protected void onClosed(Event event) {
    privatePlayerInfoController.dispose();
  }

  public void initialize() {
    super.initialize();
    JavaFxUtil.bindManagedToVisible(avatarImageView, defaultIconImageView);
    avatarImageView.visibleProperty().bind(avatarImageView.imageProperty().isNotNull());
    defaultIconImageView.visibleProperty().bind(avatarImageView.imageProperty().isNull());
    JavaFxUtil.fixScrollSpeed(gameDetailScrollPane);
    userOffline = false;
    chatService.addChatUsersByNameListener(change -> {
      if (change.wasRemoved()) {
        onPlayerDisconnected(change.getKey());
      }
      if (change.wasAdded()) {
        onPlayerConnected(change.getKey());
      }
    });
  }

  @Override
  protected TextInputControl messageTextField() {
    return messageTextField;
  }

  @Override
  protected WebView getMessagesWebView() {
    return messagesWebView;
  }

  @Override
  public void onChatMessage(ChatMessage chatMessage) {
    Optional<PlayerBean> playerOptional = playerService.getPlayerByNameIfOnline(chatMessage.getUsername());
    ChatPrefs chatPrefs = preferencesService.getPreferences().getChat();

    if (playerOptional.isPresent() && playerOptional.get().getSocialStatus() == FOE && chatPrefs.getHideFoeMessages()) {
      return;
    }

    super.onChatMessage(chatMessage);

    if (!hasFocus()) {
      audioService.playPrivateMessageSound();
      showNotificationIfNecessary(chatMessage);
      setUnread(true);
      incrementUnreadMessagesCount(1);
      eventBus.post(new UnreadPrivateMessageEvent(chatMessage));
    }
  }

  private void updateAvatarInTab(AvatarBean avatarBean) {
    Image avatar = avatarService.loadAvatar(avatarBean);
    JavaFxUtil.runLater(() -> avatarImageView.setImage(avatar));
  }

  @VisibleForTesting
  void onPlayerDisconnected(String userName) {
    if (!userName.equals(getReceiver())) {
      return;
    }
    userOffline = true;
    JavaFxUtil.runLater(() -> onChatMessage(new ChatMessage(userName, Instant.now(), i18n.get("chat.operator") + ":", i18n.get("chat.privateMessage.playerLeft", userName), true)));
  }

  @VisibleForTesting
  void onPlayerConnected(String userName) {
    if (!userOffline || !userName.equals(getReceiver())) {
      return;
    }
    userOffline = false;
    JavaFxUtil.runLater(() -> onChatMessage(new ChatMessage(userName, Instant.now(), i18n.get("chat.operator") + ":", i18n.get("chat.privateMessage.playerReconnect", userName), true)));
  }
}
