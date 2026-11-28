package my.edu.um.adwise.model.user;

/** Manages the asset list and prices. Owner: B */
public class Admin extends User {

    public Admin(String id, String username, String passwordHash) {
        super(id, username, passwordHash);
    }

    @Override
    public Screen[] getMenu() {
        return new Screen[] { Screen.ASSET_MANAGER, Screen.INVESTORS };
    }

    @Override
    public boolean canAccess(Screen screen) {
        return screen == Screen.ASSET_MANAGER || screen == Screen.INVESTORS;
    }

    @Override
    public String toFileLine() {
        return "ADMIN|" + id + "|" + username + "|" + passwordHash + "|-|-|-|-";
    }
}
