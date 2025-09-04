// MainActivity.kt
package com.example.navigation   // ← 네 패키지명으로 맞춰주세요

import android.Manifest
import android.os.Bundle
import android.view.View
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.FragmentContainerView
import com.google.android.libraries.navigation.NavigationApi
import com.google.android.libraries.navigation.Navigator
import com.google.android.libraries.navigation.RoutingOptions
import com.google.android.libraries.navigation.SupportNavigationFragment
import com.google.android.libraries.navigation.Waypoint
import androidx.fragment.app.commit


class MainActivity : AppCompatActivity() {

    // 컨테이너 ID는 Activity가 관리(재생성 시에도 동일 값 유지)
    private val containerId: Int = View.generateViewId()
    private val fragmentTag: String = "nav_fragment"

    // 위치 권한 런처
    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        // 권한 응답 후 네비게이션 초기화 시도
        startCyclingNav()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1) 위치 권한 요청
        permLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )

        // 2) Compose UI에서 프래그먼트 컨테이너만 렌더
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    NavigationFragmentContainer(
                        containerId = containerId,
                        onContainerReady = { attachNavFragmentIfNeeded() }
                    )
                }
            }
        }
    }

    private fun attachNavFragmentIfNeeded() {
        val fm = supportFragmentManager
        if (fm.findFragmentByTag(fragmentTag) == null) {
            fm.commit {
                setReorderingAllowed(true)
                replace(containerId, SupportNavigationFragment(), fragmentTag)
            }
        }
    }




    /** Navigation SDK 초기화 & 자전거 모드 턴바이턴 시작 */
    private fun startCyclingNav() {
        NavigationApi.getNavigator(this, object : NavigationApi.NavigatorListener {
            override fun onNavigatorReady(navigator: Navigator) {
                // ★ 테스트 좌표(한강 일대 예시) — 필요에 맞게 변경
                val origin = Waypoint.Builder().setLatLng(37.5271, 127.0403).build()
                val dest   = Waypoint.Builder().setLatLng(37.5207, 126.9121).build()

                val opts = RoutingOptions()
                    .travelMode(RoutingOptions.TravelMode.CYCLING) // 자전거 모드

                navigator.setDestinations(listOf(origin, dest), opts)
                    .setOnResultListener { status ->
                        if (status == Navigator.RouteStatus.OK) {
                            navigator.setAudioGuidance(
                                Navigator.AudioGuidance.VOICE_ALERTS_AND_GUIDANCE
                            )
                            navigator.startGuidance()
                        } else {
                            // TODO: 경로 계산 실패 처리(로그/토스트 등)
                        }
                    }
            }

            override fun onError(@NavigationApi.ErrorCode errorCode: Int) {
                // TODO: 키 제한/네트워크/제품 접근 오류 로깅
            }
        })
    }
}

@Composable
private fun NavigationFragmentContainer(
    containerId: Int,
    onContainerReady: () -> Unit
) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            FragmentContainerView(ctx).apply {
                id = containerId
                onContainerReady()  // ✅ 이렇게만 호출
            }
        }
    )
}

