package com.example.shizukukeymapper;

interface IRemoteService {
    void injectTouch(int action, float x, float y);
    void injectKey(int keyCode, int action);
    void destroy() = 16777114;
}
