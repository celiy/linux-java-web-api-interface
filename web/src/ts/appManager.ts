const apps: { name: string; icon: string; component: (() => Promise<typeof import("*.vue")>) | (() => Promise<typeof import("*.vue")>); }[] = [];
const openedApps = [];

export function getApps() {
    apps.push({
        name: "Terminal",
        icon: "terminal",
        component: () => import("../pages/terminal.vue"),
    });

    apps.push({
        name: "File Manager",
        icon: "folder",
        component: () => import("../pages/fileManager.vue"),
    });

    return apps;
}