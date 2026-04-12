import 'dart:convert';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:stomp_dart_client/stomp_dart_client.dart';
import '../../../core/constants/api_constants.dart';
import '../../../core/storage/secure_storage.dart';
import '../../../features/auth/providers/auth_provider.dart';
import '../data/chat_repository.dart';
import '../models/message_model.dart';

/// Chat repository provider.
final chatRepositoryProvider = Provider<ChatRepository>((ref) {
  final client = ref.read(dioClientProvider);
  return ChatRepository(client);
});

/// Chat state.
class ChatState {
  final List<MessageModel> messages;
  final bool isLoading;
  final bool isConnected;
  final String? error;

  const ChatState({
    this.messages = const [],
    this.isLoading = false,
    this.isConnected = false,
    this.error,
  });

  ChatState copyWith({
    List<MessageModel>? messages,
    bool? isLoading,
    bool? isConnected,
    String? error,
  }) =>
      ChatState(
        messages: messages ?? this.messages,
        isLoading: isLoading ?? this.isLoading,
        isConnected: isConnected ?? this.isConnected,
        error: error,
      );
}

/// Chat notifier — handles STOMP WebSocket + REST fallback.
class ChatNotifier extends StateNotifier<ChatState> {
  final ChatRepository _repo;
  final SecureStorage _storage;
  StompClient? _stompClient;
  String? _currentMatchId;

  ChatNotifier(this._repo, this._storage) : super(const ChatState());

  /// Load chat history and connect WebSocket.
  Future<void> openChat(String matchId) async {
    _currentMatchId = matchId;
    state = state.copyWith(isLoading: true, error: null);

    try {
      // Load history first
      final messages = await _repo.getHistory(matchId);
      state = state.copyWith(messages: messages, isLoading: false);

      // Connect STOMP
      _connectStomp(matchId);
    } catch (e) {
      state = state.copyWith(
        isLoading: false,
        error: 'Failed to load chat',
      );
    }
  }

  void _connectStomp(String matchId) {
    _stompClient?.deactivate();

    _stompClient = StompClient(
      config: StompConfig.sockJS(
        url: ApiConstants.wsUrl,
        onConnect: (frame) {
          state = state.copyWith(isConnected: true);

          // Subscribe to chat topic
          _stompClient?.subscribe(
            destination: '/topic/chat/$matchId',
            callback: (frame) {
              if (frame.body != null) {
                try {
                  final data = jsonDecode(frame.body!);
                  final message = MessageModel.fromJson(data);
                  state = state.copyWith(
                    messages: [...state.messages, message],
                  );
                } catch (_) {}
              }
            },
          );
        },
        onDisconnect: (_) {
          state = state.copyWith(isConnected: false);
        },
        onWebSocketError: (error) {
          print('⚠️ WebSocket error: $error');
        },
      ),
    );

    _stompClient?.activate();
  }

  /// Send a message via STOMP (or REST fallback).
  Future<void> sendMessage(String content) async {
    if (_currentMatchId == null) return;

    final senderId = await _storage.getUserId() ?? '';

    if (_stompClient != null && state.isConnected) {
      // Send via STOMP
      _stompClient?.send(
        destination: '/app/chat.send',
        body: jsonEncode({
          'matchId': _currentMatchId,
          'senderId': senderId,
          'content': content,
        }),
      );
    } else {
      // REST fallback
      await _repo.sendMessage(
        matchId: _currentMatchId!,
        senderId: senderId,
        content: content,
      );

      // Manually add to local state since no STOMP broadcast
      final msg = MessageModel(
        id: DateTime.now().millisecondsSinceEpoch.toString(),
        matchId: _currentMatchId!,
        senderId: senderId,
        content: content,
        sentAt: DateTime.now(),
      );
      state = state.copyWith(messages: [...state.messages, msg]);
    }
  }

  /// Disconnect WebSocket.
  void closeChat() {
    _stompClient?.deactivate();
    _stompClient = null;
    _currentMatchId = null;
    state = const ChatState();
  }

  @override
  void dispose() {
    closeChat();
    super.dispose();
  }
}

/// Chat provider.
final chatProvider = StateNotifierProvider<ChatNotifier, ChatState>((ref) {
  final repo = ref.read(chatRepositoryProvider);
  final storage = ref.read(secureStorageProvider);
  return ChatNotifier(repo, storage);
});
