import 'package:graphql_flutter/graphql_flutter.dart';
import '../constants/api_constants.dart';
import '../storage/secure_storage.dart';

/// GraphQL client configuration with JWT auth.
class GraphQLClientFactory {
  final SecureStorage _storage;

  GraphQLClientFactory(this._storage);

  GraphQLClient createClient() {
    final authLink = AuthLink(
      getToken: () async {
        final token = await _storage.getToken();
        return token != null ? 'Bearer $token' : null;
      },
    );

    final httpLink = HttpLink(ApiConstants.graphqlUrl);

    return GraphQLClient(
      link: authLink.concat(httpLink),
      cache: GraphQLCache(),
    );
  }
}
