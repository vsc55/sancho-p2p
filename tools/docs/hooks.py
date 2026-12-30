"""MkDocs hooks for the documentation site (see mkdocs.yml)."""

import posixpath
import re
from pathlib import Path

from mkdocs.structure.files import File

CHANGELOG = "changelog.md"
LINK = re.compile(r"(\]\()([^)\s#]+)")


def on_files(files, config):
    """Publish the CHANGELOG.md of the repository as a page."""
    changelog = Path(config.config_file_path).with_name("CHANGELOG.md")
    files.append(File.generated(config, CHANGELOG, content=changelog.read_text(encoding="utf-8")))
    return files


def on_page_context(context, page, config, nav):
    """The changelog is not in docs/, so its edit link has to be set by hand."""
    if page.file.src_uri == CHANGELOG:
        page.edit_url = config.repo_url.rstrip("/") + "/edit/main/CHANGELOG.md"
    return context


def on_page_markdown(markdown, page, config, files):
    """Point the links to files outside docs/ to GitHub, where they exist."""
    source = page.file.src_uri
    folder = "" if source == CHANGELOG else posixpath.dirname("docs/" + source)

    def replace(match):
        target = match.group(2)
        if "://" in target or target.startswith("mailto:"):
            return match.group(0)
        path = posixpath.normpath(posixpath.join(folder, target))
        if path.startswith("docs/"):
            if source == CHANGELOG:
                return match.group(1) + path[len("docs/"):]
            return match.group(0)
        return match.group(1) + config.repo_url.rstrip("/") + "/blob/main/" + path

    return LINK.sub(replace, markdown)
