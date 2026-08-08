#!/usr/bin/env python3
"""Download Maven artifacts (POM + JAR) using curl, handling transitive dependencies."""
import os, re, subprocess, xml.etree.ElementTree as ET, concurrent.futures

NS = {'m': 'http://maven.apache.org/POM/4.0.0'}
BASE = 'https://maven.aliyun.com/repository/public'
REPO = '/root/.m2/repository'
CENTRAL_BASE = 'https://repo.maven.apache.org/maven2'

def local_path(gid, aid, ver, ext='pom'):
    return os.path.join(REPO, gid.replace('.', '/'), aid, ver, f'{aid}-{ver}.{ext}')

def artifact_url(gid, aid, ver, ext='pom'):
    return f'{BASE}/{gid.replace(".", "/")}/{aid}/{ver}/{aid}-{ver}.{ext}'

def download_artifact(gid, aid, ver, ext='pom'):
    local = local_path(gid, aid, ver, ext)
    if os.path.exists(local) and os.path.getsize(local) > 100:
        return True
    os.makedirs(os.path.dirname(local), exist_ok=True)
    url = artifact_url(gid, aid, ver, ext)
    try:
        subprocess.run(['curl', '-sL', '--max-time', '30', '-4', url, '-o', local],
                      capture_output=True, timeout=35)
        return os.path.exists(local) and os.path.getsize(local) > 100
    except:
        return False

def parse_pom_deps(pom_file):
    """Extract dependencies (groupId, artifactId, version, scope, optional) from a POM."""
    deps = []
    props = {}
    try:
        tree = ET.parse(pom_file)
        root = tree.getroot()

        # Properties
        props = {}
        props_elem = root.find('m:properties', NS)
        if props_elem is not None:
            for child in props_elem:
                tag = child.tag.split('}')[-1]
                props[tag] = child.text or ''

        # Also inherit parent properties
        parent = root.find('m:parent', NS)
        if parent is not None:
            pgid = parent.find('m:groupId', NS)
            paid = parent.find('m:artifactId', NS)
            pver = parent.find('m:version', NS)
            if pgid is not None and paid is not None and pver is not None:
                parent_pom = local_path(pgid.text, paid.text, pver.text)
                if os.path.exists(parent_pom):
                    _, parent_props = parse_pom_deps(parent_pom)
                    # Parent properties are overridden by child
                    merged = dict(parent_props)
                    merged.update(props)
                    props = merged

        # Dependencies
        for dep in root.findall('.//m:dependency', NS):
            gid_e = dep.find('m:groupId', NS)
            aid_e = dep.find('m:artifactId', NS)
            ver_e = dep.find('m:version', NS)
            scope_e = dep.find('m:scope', NS)
            opt_e = dep.find('m:optional', NS)

            if gid_e is None or aid_e is None:
                continue

            gid = gid_e.text
            aid = aid_e.text
            ver = ver_e.text if ver_e is not None else None
            scope = scope_e.text if scope_e is not None else 'compile'
            optional = opt_e is not None and opt_e.text == 'true'

            # Resolve version from properties
            if ver:
                m = re.match(r'\$\{([^}]+)\}', ver)
                if m:
                    ver = props.get(m.group(1), '')
                    if not ver:
                        continue
            else:
                continue  # version managed by BOM, skip for now

            deps.append((gid, aid, ver, scope, optional))

    except Exception as e:
        pass
    return deps, props

def download_pom_recursive(gid, aid, ver, visited=None, depth=0):
    """Download a POM and its parent POM recursively."""
    if visited is None:
        visited = set()
    key = f'{gid}:{aid}:{ver}'
    if key in visited or depth > 15:
        return
    visited.add(key)

    pom = local_path(gid, aid, ver)
    if not os.path.exists(pom) or os.path.getsize(pom) < 100:
        if not download_artifact(gid, aid, ver, 'pom'):
            return

    # Download parent POM
    try:
        tree = ET.parse(pom)
        root = tree.getroot()
        parent = root.find('m:parent', NS)
        if parent is not None:
            pgid = parent.find('m:groupId', NS)
            paid = parent.find('m:artifactId', NS)
            pver = parent.find('m:version', NS)
            if pgid is not None and paid is not None and pver is not None:
                download_pom_recursive(pgid.text, paid.text, pver.text, visited, depth+1)
    except:
        pass

def download_deps_recursive(gid, aid, ver, scope_filter=None, visited=None, depth=0, max_depth=8):
    """Download a POM, its JAR, and recursively download dependencies."""
    if visited is None:
        visited = set()
    key = f'{gid}:{aid}:{ver}'
    if key in visited or depth > max_depth:
        return
    visited.add(key)

    # Download POM (and parent POMs)
    download_pom_recursive(gid, aid, ver)

    pom = local_path(gid, aid, ver)
    if not os.path.exists(pom):
        return

    # Download JAR
    jar = local_path(gid, aid, ver, 'jar')
    if not os.path.exists(jar):
        download_artifact(gid, aid, ver, 'jar')

    # Parse dependencies and download recursively
    deps, _ = parse_pom_deps(pom)
    for d_gid, d_aid, d_ver, d_scope, d_optional in deps:
        # Skip test and provided scope (unless we want them)
        if d_scope in ('test', 'provided'):
            continue
        if d_optional and depth > 2:
            continue
        download_deps_recursive(d_gid, d_aid, d_ver, scope_filter, visited, depth+1, max_depth)

def download_plugin(gid, aid, ver):
    """Download a Maven plugin and all its dependencies."""
    print(f'Downloading plugin: {gid}:{aid}:{ver}')
    download_deps_recursive(gid, aid, ver, max_depth=6)
    # Also download the JAR
    download_artifact(gid, aid, ver, 'jar')

if __name__ == '__main__':
    # Download essential Maven plugins
    plugins = [
        ('org.apache.maven.plugins', 'maven-resources-plugin', '3.3.1'),
        ('org.apache.maven.plugins', 'maven-compiler-plugin', '3.13.0'),
    ]

    for gid, aid, ver in plugins:
        download_plugin(gid, aid, ver)
        print(f'  Done: {gid}:{aid}:{ver}')

    # Download dddjava-core dependencies
    print('\nDownloading dddjava-core dependencies...')
    core_deps = [
        ('org.springframework.boot', 'spring-boot-starter', None),
        ('org.springframework.boot', 'spring-boot-starter-aop', None),
        ('org.springframework.boot', 'spring-boot-starter-validation', None),
        ('org.springframework.boot', 'spring-boot-starter-json', None),
        ('org.springframework', 'spring-tx', None),
        ('org.slf4j', 'slf4j-api', None),
        ('com.fasterxml.jackson.core', 'jackson-databind', None),
        ('com.fasterxml.jackson.datatype', 'jackson-datatype-jsr310', None),
        ('org.projectlombok', 'lombok', None),
        ('org.mapstruct', 'mapstruct', None),
        ('cn.hutool', 'hutool-core', None),
    ]

    # Read versions from parent POM's dependencyManagement
    # First, resolve versions from Spring Boot BOM
    sb_pom = local_path('org.springframework.boot', 'spring-boot-dependencies', '3.5.0')
    parent_pom = local_path('com.dddjava', 'dddjava-parent', '1.0.0-SNAPSHOT')

    # Parse parent POM for explicit versions
    _, parent_props = parse_pom_deps(parent_pom)

    # Parse Spring Boot BOM for managed versions
    sb_tree = ET.parse(sb_pom)
    sb_root = sb_tree.getroot()
    managed_versions = {}
    for dep in sb_root.findall('.//m:dependency', NS):
        g = dep.find('m:groupId', NS)
        a = dep.find('m:artifactId', NS)
        v = dep.find('m:version', NS)
        if g is not None and a is not None and v is not None:
            ver = v.text
            m = re.match(r'\$\{([^}]+)\}', ver)
            if m:
                ver = parent_props.get(m.group(1), sb_root.find('m:properties', NS) and sb_root.find('m:properties', NS).find(f'm:{m.group(1)}', NS) is not None and sb_root.find('m:properties', NS).find(f'm:{m.group(1)}', NS).text or '')
            if ver:
                managed_versions[f'{g.text}:{a.text}'] = ver

    # Also check parent POM's dependencyManagement
    parent_tree = ET.parse(parent_pom)
    parent_root = parent_tree.getroot()
    for dep in parent_root.findall('.//m:dependency', NS):
        g = dep.find('m:groupId', NS)
        a = dep.find('m:artifactId', NS)
        v = dep.find('m:version', NS)
        if g is not None and a is not None and v is not None:
            ver = v.text
            m = re.match(r'\$\{([^}]+)\}', ver)
            if m:
                ver = parent_props.get(m.group(1), '')
            if ver:
                managed_versions[f'{g.text}:{a.text}'] = ver

    for gid, aid, _ in core_deps:
        key = f'{gid}:{aid}'
        ver = managed_versions.get(key, '')
        if not ver:
            print(f'  WARNING: Cannot find version for {key}, skipping')
            continue
        print(f'  Downloading {key}:{ver}')
        download_deps_recursive(gid, aid, ver, max_depth=8)

    # Count downloaded files
    jar_count = 0
    pom_count = 0
    for dirpath, dirnames, filenames in os.walk(REPO):
        for f in filenames:
            if f.endswith('.jar'):
                jar_count += 1
            elif f.endswith('.pom'):
                pom_count += 1
    print(f'\nTotal: {jar_count} JARs, {pom_count} POMs in local repo')
    print('Done!')
