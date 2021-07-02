part of judo.ui.pages.utility;

class ColumnDefinition {

  ColumnDefinition(this.xmiID, this.index, this.name, this.sortable, {this.asc = false});

  String xmiID;
  int index;
  String name;
  bool sortable;
  bool asc;
}
