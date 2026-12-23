public class ScreenAccess {
    public static boolean isAdminScreen(Class<?> screen) {
        return screen == AdminHomeScreen.class || screen == AdminCategoriesScreen.class
                || screen == AdminItemsScreen.class;
    }

    public static boolean canOpen(Class<?> screen, boolean admin) {
        return admin == isAdminScreen(screen);
    }

    public static Class<?> homeScreen(boolean admin) {
        return admin ? AdminHomeScreen.class : HomeScreen.class;
    }
}
