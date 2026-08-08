#!/usr/bin/env python3
"""Recursively download all missing POM files (parent POMs and import BOMs) using curl."""
import os, re, subprocess, xml.etree.ElementTree as ET, concurrent.futures

NS = {'m': 'http://maven.apache.org/POM/4.0.0'}
BASE = 'https://maven.aliyun.com/repository/public'
REPO = '/root/.m2/repository'

def pom_path(gid, aid, ver):
    return os.path.join(REPO, gid.replace('.', '/'), aid, ver, f'{aid}-{ver}.pom')

def pom_url(gid, aid, ver):
    return f'{BASE}/{gid.replace(".", "/")}/{aid}/{ver}/{aid}-{ver}.pom'

def extract_needs(pom_file):
    """Extract parent POM and import-scope BOM references from a POM file."""
    needs = []
    try:
        tree = ET.parse(pom_file)
        root = tree.getroot()

        # Parent POM
        parent = root.find('m:parent', NS)
        if parent is not None:
            pgid = parent.find('m:groupId', NS)
            paid = parent.find('m:artifactId', NS)
            pver = parent.find('m:version', NS)
            if pgid is not None and paid is not None and pver is not None:
                needs.append((pgid.text, paid.text, pver.text))

        # Properties for version resolution
        props = {}
        props_elem = root.find('m:properties', NS)
        if props_elem is not None:
            for child in props_elem:
                tag = child.tag.split('}')[-1]
                props[tag] = child.text or ''

        # Import-scope dependencies
        for dep in root.findall('.//m:dependency', NS):
            scope_elem = dep.find('m:scope', NS)
            type_elem = dep.find('m:type', NS)
            if scope_elem is not None and scope_elem.text == 'import':
                gid = dep.find('m:groupId', NS)
                aid = dep.find('m:artifactId', NS)
                ver = dep.find('m:version', NS)
                if gid is not None and aid is not None and ver is not None:
                    resolved = ver.text
                    m = re.match(r'\$\{([^}]+)\}', ver.text)
                    if m:
                        resolved = props.get(m.group(1), '')
                        if not resolved:
                            continue
                    needs.append((gid.text, aid.text, resolved))
    except Exception as e:
        pass
    return needs

def download_pom(gid, aid, ver):
    local = pom_path(gid, aid, ver)
    if os.path.exists(local) and os.path.getsize(local) > 100:
        return None  # already exists
    os.makedirs(os.path.dirname(local), exist_ok=True)
    url = pom_url(gid, aid, ver)
    try:
        result = subprocess.run(['curl', '-sL', '--max-time', '30', '-4', url, '-o', local],
                                capture_output=True, timeout=35)
        if os.path.exists(local) and os.path.getsize(local) > 100:
            return (gid, aid, ver, local)
        else:
            return None
    except:
        return None

def find_all_missing(max_iterations=10):
    """Iteratively find and download all missing POMs."""
    for iteration in range(max_iterations):
        # Scan all POM files in repo
        all_poms = []
        for dirpath, dirnames, filenames in os.walk(REPO):
            for f in filenames:
                if f.endswith('.pom') and not f.endswith('.lastUpdated'):
                    all_poms.append(os.path.join(dirpath, f))

        # Extract all needed POMs
        needed = set()
        for pom_file in all_poms:
            for gid, aid, ver in extract_needs(pom_file):
                if not os.path.exists(pom_path(gid, aid, ver)):
                    needed.add((gid, aid, ver))

        if not needed:
            print(f'Iteration {iteration}: All POMs resolved!')
            return True

        print(f'Iteration {iteration}: {len(needed)} missing POMs to download')
        # Download in parallel
        with concurrent.futures.ThreadPoolExecutor(max_workers=20) as executor:
            futures = {executor.submit(download_pom, gid, aid, ver): (gid, aid, ver) for gid, aid, ver in needed}
            downloaded = 0
            for future in concurrent.futures.as_completed(futures):
                result = future.result()
                if result:
                    downloaded += 1
            print(f'  Downloaded {downloaded}/{len(needed)}')

    return False

if __name__ == '__main__':
    success = find_all_missing()
    print('SUCCESS' if success else 'INCOMPLETE - some POMs could not be downloaded')
