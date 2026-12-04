// Geely/ECARX DIM navi interaction channel, as implemented by
// com.autolink.diminteraction/.DIMNaviInteractioncService on the 博越L (FX11) head unit.
//
// The factory cluster is not an Android display: its navigation card is filled by whatever app
// binds this service and pushes turn-by-turn data. The stock 高德 (com.geely.map) is one such
// client. The method order below is load-bearing - it fixes the binder transaction codes
// (1..0x1c) that the installed service dispatches on, so do not reorder or insert methods.
package com.autolink.adapterbinder;

import android.graphics.Bitmap;
import android.os.Bundle;

interface IDimNaviInteractioncService {
    void notifyNavigationStatus(int status);                                    // 1
    void updateNavigationTurnId(int turnId);                                    // 2
    void updateNavigationTurnSVG(String svg);                                   // 3
    void notifyDestinationReached(String name, in Bitmap icon);                 // 4
    void notifyDestinationReachedMsgInt(String name, int message);              // 5
    void updateDayNightMode(int mode);                                          // 6
    void updateDistanceToDestination(int meters);                               // 7
    void updateDistanceToNextGuidancePoint(int meters);                         // 8
    void updateDistanceToNextGuidancePointMsgInt(String text, int meters);      // 9
    void updateDriveDirection(int direction);                                   // a
    void notifyTurnByTurnEvent(int event);                                      // b
    void updateETA(int seconds);                                                // c
    void updateMuteState(int state);                                            // d
    void updateTurnByTurnArrowBitmap(in Bitmap arrow);                          // e
    void updateTurnByTurnArrowInt(int arrow);                                   // f
    void updateTurnByTurnArrowStr(String arrow);                                // 10
    void updateExtensionInfo(in Bundle info);                                   // 11
    void updateHighwayExitInfo(String info);                                    // 12
    void updateLaneInfo(in String[] names, in Bitmap[] icons);                  // 13
    void updateLastRangeInfo(String info);                                      // 14
    void updateNaviInfo(String info);                                           // 15
    void updateNaviStatus(String status);                                       // 16
    void updateNextGuidancePointName(String name);                              // 17
    void updateRoadCameraInfo(String info);                                     // 18
    void updateAddresses(int type, in String[] addresses);                      // 19
    void updateSearchAddresses(int type, in String[] addresses, String query);   // 1a
    void updateServiceAreaInfo(String info);                                    // 1b
    void updateTrafficLightInfo(String info);                                   // 1c
}
