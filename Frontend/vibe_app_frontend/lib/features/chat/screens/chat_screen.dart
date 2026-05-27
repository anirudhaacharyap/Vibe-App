import 'dart:ui';
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../../../app/theme.dart';
import '../../../core/utils/date_formatter.dart';

import '../../../shared/widgets/vibe_avatar.dart';
import '../../../features/auth/providers/auth_provider.dart';
import '../models/message_model.dart';
import '../providers/chat_provider.dart';

/// Chat screen with glass app bar, STOMP WebSocket, message bubbles.
class ChatScreen extends ConsumerStatefulWidget {
  final String matchId;
  final String matchName;

  const ChatScreen({
    super.key,
    required this.matchId,
    required this.matchName,
  });

  @override
  ConsumerState<ChatScreen> createState() => _ChatScreenState();
}

class _ChatScreenState extends ConsumerState<ChatScreen> {
  final _messageController = TextEditingController();
  final _scrollController = ScrollController();
  String? _currentUserId;
  bool _showMusicBanner = true;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) async {
      _currentUserId =
          await ref.read(secureStorageProvider).getUserId();
      ref.read(chatProvider.notifier).openChat(widget.matchId);
    });
  }

  @override
  void dispose() {
    _messageController.dispose();
    _scrollController.dispose();
    // Don't close chat here — let provider handle lifecycle
    super.dispose();
  }

  void _sendMessage() {
    final text = _messageController.text.trim();
    if (text.isEmpty) return;

    ref.read(chatProvider.notifier).sendMessage(text);
    _messageController.clear();

    // Scroll to bottom
    Future.delayed(const Duration(milliseconds: 100), () {
      if (_scrollController.hasClients) {
        _scrollController.animateTo(
          _scrollController.position.maxScrollExtent,
          duration: const Duration(milliseconds: 200),
          curve: Curves.easeOut,
        );
      }
    });
  }

  @override
  Widget build(BuildContext context) {
    final chatState = ref.watch(chatProvider);

    return Scaffold(
      backgroundColor: VibeColors.background,
      body: SafeArea(
        child: Column(
          children: [
            // Glass app bar
            _buildAppBar(chatState.isConnected),

            // Shared music banner
            if (_showMusicBanner) _buildMusicBanner(),

            // Messages
            Expanded(
              child: chatState.isLoading
                  ? const Center(
                      child: CircularProgressIndicator(
                          color: VibeColors.primary))
                  : _buildMessageList(chatState.messages),
            ),

            // Input bar
            _buildInputBar(),
          ],
        ),
      ),
    );
  }

  /// Glass effect app bar.
  Widget _buildAppBar(bool isConnected) {
    return ClipRect(
      child: BackdropFilter(
        filter: ImageFilter.blur(sigmaX: 10, sigmaY: 10),
        child: Container(
          padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
          decoration: BoxDecoration(
            color: VibeColors.surfaceLowest.withOpacity(0.9),
            border: const Border(
              bottom: BorderSide(color: VibeColors.ink, width: 2),
            ),
          ),
          child: Row(
            children: [
              Semantics(
                button: true,
                label: 'Go back',
                child: GestureDetector(
                  onTap: () => context.pop(),
                  child: const Icon(Icons.arrow_back, color: VibeColors.ink),
                ),
              ),
              const SizedBox(width: 12),
              VibeAvatar(
                size: VibeAvatarSize.small,
                initials: widget.matchName.isNotEmpty
                    ? widget.matchName[0]
                    : '?',
              ),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(widget.matchName, style: VibeTextStyles.titleLg),
                    Text(
                      isConnected ? 'Online' : 'Connecting...',
                      style: VibeTextStyles.labelSm.copyWith(
                        color: isConnected
                            ? const Color(0xFF4CAF50)
                            : VibeColors.outline,
                      ),
                    ),
                  ],
                ),
              ),
              Text(
                '87%',
                style: VibeTextStyles.labelMd.copyWith(
                  color: VibeColors.accentVibe,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  /// Shared music banner.
  Widget _buildMusicBanner() {
    return AnimatedContainer(
      duration: const Duration(milliseconds: 200),
      decoration: const BoxDecoration(
        color: VibeColors.accentVibe,
        border: Border(
          bottom: BorderSide(color: VibeColors.ink, width: 2),
        ),
      ),
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
      child: Row(
        children: [
          const Icon(Icons.music_note, color: VibeColors.ink, size: 16),
          const SizedBox(width: 8),
          Expanded(
            child: Text(
              'YOU BOTH LOVE ARCTIC MONKEYS',
              style: VibeTextStyles.labelMd,
            ),
          ),
          Semantics(
            button: true,
            label: 'Dismiss music banner',
            child: GestureDetector(
              onTap: () => setState(() => _showMusicBanner = false),
              child: const Icon(Icons.close, color: VibeColors.ink, size: 16),
            ),
          ),
        ],
      ),
    );
  }

  /// Message list.
  Widget _buildMessageList(List<MessageModel> messages) {
    if (messages.isEmpty) {
      return Center(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text('SAY SOMETHING', style: VibeTextStyles.headlineSm),
            const SizedBox(height: 8),
            Text('Break the ice!', style: VibeTextStyles.bodySm),
          ],
        ),
      );
    }

    return ListView.builder(
      controller: _scrollController,
      padding: const EdgeInsets.all(16),
      itemCount: messages.length,
      itemBuilder: (context, index) {
        final message = messages[index];
        final isSent = message.senderId == _currentUserId;

        // Date separator
        Widget? dateSeparator;
        if (index == 0 ||
            !_isSameDay(
              messages[index].sentAt,
              messages[index - 1].sentAt,
            )) {
          dateSeparator = Center(
            child: Padding(
              padding: const EdgeInsets.symmetric(vertical: 12),
              child: Container(
                padding: const EdgeInsets.symmetric(
                    horizontal: 12, vertical: 4),
                decoration: BoxDecoration(
                  color: VibeColors.surfaceContainer,
                  border: Border.all(color: VibeColors.ink, width: 1),
                  borderRadius: BorderRadius.zero,
                ),
                child: Text(
                  DateFormatter.chatDate(message.sentAt),
                  style: VibeTextStyles.labelSm,
                ),
              ),
            ),
          );
        }

        return Column(
          children: [
            if (dateSeparator != null) dateSeparator,
            _MessageBubble(
              message: message,
              isSent: isSent,
            ),
          ],
        );
      },
    );
  }

  bool _isSameDay(DateTime a, DateTime b) {
    return a.year == b.year && a.month == b.month && a.day == b.day;
  }

  /// Bottom input bar.
  Widget _buildInputBar() {
    return Container(
      decoration: const BoxDecoration(
        color: VibeColors.surfaceLowest,
        border: Border(
          top: BorderSide(color: VibeColors.ink, width: 2),
        ),
      ),
      padding: const EdgeInsets.all(12),
      child: Row(
        children: [
          Expanded(
            child: Container(
              decoration: BoxDecoration(
                color: VibeColors.surfaceLowest,
                border: Border.all(color: VibeColors.ink, width: 2),
                borderRadius: BorderRadius.zero,
              ),
              child: TextField(
                controller: _messageController,
                style: VibeTextStyles.bodyMd,
                decoration: InputDecoration(
                  hintText: 'TYPE SOMETHING...',
                  hintStyle: VibeTextStyles.bodySm.copyWith(
                    color: VibeColors.outline.withOpacity(0.5),
                  ),
                  border: InputBorder.none,
                  contentPadding: const EdgeInsets.symmetric(
                      horizontal: 12, vertical: 10),
                ),
                onSubmitted: (_) => _sendMessage(),
              ),
            ),
          ),
          const SizedBox(width: 8),
          Semantics(
            button: true,
            label: 'Send message',
            child: GestureDetector(
              onTap: _sendMessage,
              child: Container(
                width: 48,
                height: 48,
                decoration: BoxDecoration(
                  color: VibeColors.primary,
                  border: Border.all(color: VibeColors.ink, width: 2),
                  borderRadius: BorderRadius.zero,
                ),
                child: const Icon(
                  Icons.arrow_upward,
                  color: Colors.white,
                  size: 24,
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

// ─── Message Bubble ──────────────────────────────────────
class _MessageBubble extends StatelessWidget {
  final MessageModel message;
  final bool isSent;

  const _MessageBubble({required this.message, required this.isSent});

  @override
  Widget build(BuildContext context) {
    final maxWidth = MediaQuery.of(context).size.width * 0.75;

    return Align(
      alignment: isSent ? Alignment.centerRight : Alignment.centerLeft,
      child: Container(
        constraints: BoxConstraints(maxWidth: maxWidth),
        margin: const EdgeInsets.only(bottom: 8),
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
        decoration: BoxDecoration(
          color: isSent ? VibeColors.primary : VibeColors.surfaceLowest,
          border: Border.all(color: VibeColors.ink, width: 2),
          borderRadius: BorderRadius.zero,
          boxShadow: VibeShadows.pressed,
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.end,
          children: [
            Text(
              message.content,
              style: VibeTextStyles.bodyMd.copyWith(
                color: isSent ? Colors.white : VibeColors.ink,
              ),
            ),
            const SizedBox(height: 4),
            Text(
              DateFormatter.time(message.sentAt),
              style: VibeTextStyles.labelSm.copyWith(
                color: isSent
                    ? Colors.white.withOpacity(0.7)
                    : VibeColors.outline,
                fontSize: 10,
              ),
            ),
          ],
        ),
      ),
    );
  }
}
