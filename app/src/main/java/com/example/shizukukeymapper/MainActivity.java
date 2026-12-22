private void bindShizukuService() {
    ComponentName component = new ComponentName(this, ShizukuInjectService.class);
    Shizuku.UserServiceArgs args = new Shizuku.UserServiceArgs(component)
        .daemon(false)
        .processNameSuffix("shizuku_service")
        .debuggable(false)
        .version(1);
    Shizuku.bindUserService(args, connection);
    updateStatus("Đang bind Shizuku Service...");
}
