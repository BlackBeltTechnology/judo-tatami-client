import 'package:openapi_dart_common/openapi.dart';
{{# if application.principal }}
  import 'package:{{ modelPackage application.name }}/{{ path application.name }}/store/{{ storeClassRelativePath application.principal }}';
{{/ if }}

import '../oauth.dart';
import './auth.dart';

class MobileAuth implements Auth {
  bool isAuthenticationRequired() {
    return false;
  }

  {{# if application.principal }}
    {{ principalStoreClassName application.actor }} getPrincipal() {
      return null;
    }
  {{/ if }}

  bool isAuthorized() {
    return false;
  }

  bool isLoggedIn() {
    return false;
  }

  bool isAccessTokenSet() {
    return false;
  }

  Future<String> getAccessToken() async {
    return Future.delayed(
      Duration(seconds: 0),
          () => '',
    );
  }

  Future<void> init(String url) async {}

  logout() {}

  Future<void> login() async {}

  DioClientDelegate getDioDelegate() {
    return null;
  }

  DioClientDelegate getDioDelegateWithSecurity() {
    return null;
  }

  AuthInfoStore getAuthInfo() {
    return null;
  }
}

Auth getAuth() => MobileAuth();
