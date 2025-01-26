export class AnimationUtils {
  static detailBoxTransitionAnimation(time: number = 150) {
    return TransitionEffect.OPACITY.animation({ duration: time })

  }
}