package com.example.shizukukeymapper;

interface IRemoteService {
    void injectTouch(int action, float x, float y) = 1;
    void injectKey(int keyCode, int action) = 2;
    void destroy() = 16777114;
}
