# layout/

XML layout files defining UI structure.

## activity_main.xml

Main screen layout for birth date selection.

**View IDs:**
- `startDatePicker` - DatePicker for selecting birth date
- `btnSetWallpaper` - Button to trigger wallpaper generation and scheduling

**Access Pattern:**
ViewBinding enabled - access views via `binding.startDatePicker`, `binding.btnSetWallpaper` in MainActivity.
