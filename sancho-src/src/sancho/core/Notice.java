package sancho.core;

/** A text that Sancho shows for a few seconds in the status bar. */
public record Notice(NoticeType type, String text) {
}
