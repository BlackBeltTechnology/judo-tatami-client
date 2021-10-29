part of judo.utility;

class NavigationItem {
  const NavigationItem({
    required this.route,
    this.leading,
    this.title = '',
    this.items = const [],
    this.isGroup = false,
  });

  final PageRouteInfo route;
  final Widget? leading;
  final String title;
  final List<NavigationItem> items;
  final bool isGroup;
}
