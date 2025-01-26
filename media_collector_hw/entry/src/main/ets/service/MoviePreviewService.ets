

export class MoviePreviewService {
  private static instance: MoviePreviewService;

  public static getInstance(): MoviePreviewService {
    if (!MoviePreviewService.instance) {
      MoviePreviewService.instance = new MoviePreviewService();
    }
    return MoviePreviewService.instance;
  }
}

