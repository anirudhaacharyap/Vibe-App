import '../../../core/constants/api_constants.dart';
import '../../../core/network/dio_client.dart';
import '../models/message_model.dart';

/// Chat repository — message history and sending.
class ChatRepository {
  final DioClient _client;

  ChatRepository(this._client);

  /// Load chat history for a match.
  Future<List<MessageModel>> getHistory(String matchId) async {
    final response = await _client.get(ApiConstants.chatHistory(matchId));
    return (response.data as List)
        .map((e) => MessageModel.fromJson(e))
        .toList();
  }

  /// Send a message via REST (fallback for STOMP).
  Future<void> sendMessage({
    required String matchId,
    required String senderId,
    required String content,
  }) async {
    await _client.post(
      ApiConstants.chatSend,
      data: {
        'matchId': matchId,
        'senderId': senderId,
        'content': content,
      },
    );
  }
}
