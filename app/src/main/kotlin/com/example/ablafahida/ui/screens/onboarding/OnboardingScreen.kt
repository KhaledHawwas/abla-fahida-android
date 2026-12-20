package com.example.ablafahida.ui.screens.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private data class OnboardingSlide(
  val emoji: String,
  val badge: String,
  val title: String,
  val subtitle: String,
)

private val slides = listOf(
  OnboardingSlide(
    emoji = "🍲",
    badge = "أكل بيتي أصيل",
    title = "أكل بيت سخن من إيد أمهات مصر",
    subtitle = "تصفّح مطابخ الأمهات القريبة منك واحجز غداك أو عشاك بنفس طعم ونضافة البيت، طازة يوم بيوم.",
  ),
  OnboardingSlide(
    emoji = "💚",
    badge = "أثر حقيقي 85%",
    title = "85% من كل طلب يروح للأم مباشرة",
    subtitle = "هدفنا زيادة دخل الأمهات من موهبتهن في الطبخ من غير ما يسيبوا ولادهم. كل طلب بتعمله بيفرق في بيت كامل.",
  ),
  OnboardingSlide(
    emoji = "💬",
    badge = "تواصل مباشر واستلام سهل",
    title = "كلم الأم واختار ميعاد استلامك",
    subtitle = "اسأل عن المكونات أو اطلب تعديل على ذوقك، واختار وقت استلام يناسبك في نفس اليوم (أقرب ميعاد بعد ساعتين).",
  ),
)

@Composable
fun OnboardingScreen(
  onFinish: () -> Unit,
) {
  val pagerState = rememberPagerState(pageCount = { slides.size })
  val scope = rememberCoroutineScope()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .safeDrawingPadding()
      .padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "أبلة فهيدة 🍲",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.ExtraBold,
      )
      TextButton(onClick = onFinish) {
        Text("تخطي")
      }
    }

    HorizontalPager(
      state = pagerState,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
    ) { page ->
      val slide = slides[page]
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Box(
          modifier = Modifier
            .size(160.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Text(text = slide.emoji, fontSize = 72.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Text(
            text = slide.badge,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = slide.title,
          style = MaterialTheme.typography.headlineMedium,
          textAlign = TextAlign.Center,
          color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = slide.subtitle,
          style = MaterialTheme.typography.bodyLarge,
          textAlign = TextAlign.Center,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Animated dots indicator
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      repeat(slides.size) { index ->
        val isSelected = pagerState.currentPage == index
        val width by animateDpAsState(if (isSelected) 28.dp else 8.dp, label = "dot_w")
        val color by animateColorAsState(
          if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
          label = "dot_c",
        )
        Box(
          modifier = Modifier
            .height(8.dp)
            .width(width)
            .clip(CircleShape)
            .background(color),
        )
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    Button(
      onClick = {
        if (pagerState.currentPage < slides.lastIndex) {
          scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
        } else {
          onFinish()
        }
      },
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp),
      shape = RoundedCornerShape(16.dp),
    ) {
      Text(
        text = if (pagerState.currentPage == slides.lastIndex) "يلا نبدأ 🍲" else "التالي",
        style = MaterialTheme.typography.titleMedium,
      )
    }
  }
}
