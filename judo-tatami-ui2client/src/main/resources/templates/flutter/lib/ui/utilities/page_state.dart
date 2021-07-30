import 'package:mobx/mobx.dart';

part 'page_state.g.dart';

class PageState extends _PageState with _$PageState {}

abstract class _PageState with Store {
    @observable
    bool disabledByLoading = false;

    @action
    void setDisabledByLoading(bool disabled) {
        disabledByLoading = disabled;
    }
}
