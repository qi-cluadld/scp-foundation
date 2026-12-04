#!/usr/bin/env python3
"""Publish SCP Foundation to Modrinth through the API.

Requires a Modrinth personal access token with PROJECT_CREATE, PROJECT_WRITE and VERSION_CREATE
scopes in the MODRINTH_TOKEN environment variable.

    $env:MODRINTH_TOKEN = 'mrp_...'
    python tools/publish-modrinth.py

Behaviour:
  * reads the publish text from docs/publish/
  * creates the project (slug scpfoundation) if it does not exist yet, with the icon
  * uploads the version from dist/scpfoundation-<version>.jar
  * requests public status (submits for review) when the project is a draft

Options:
  --version x.y.z   version to publish (default 0.1.2)
  --slug name       project slug (default scpfoundation)
  --no-submit       do not request public status
  --dry-run         print what would happen, without sending anything
"""

import argparse
import json
import os
import sys
import time
import urllib.error
import urllib.request

API = 'https://api.modrinth.com/v2'
UA = 'scpfoundation-publish/1.0 (https://github.com/qi-cluadld/scp-foundation)'
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PUBLISH = os.path.join(ROOT, 'docs', 'publish')


def read(name, binary=False):
    mode = 'rb' if binary else 'r'
    kwargs = {} if binary else {'encoding': 'utf-8'}
    with open(os.path.join(ROOT, name), mode, **kwargs) as handle:
        return handle.read()


def multipart(fields, files):
    boundary = '----dshboundary%s' % int(time.time() * 1000)
    body = b''
    for name, value in fields.items():
        body += ('--%s\r\nContent-Disposition: form-data; name="%s"\r\n\r\n' % (boundary, name)).encode('utf-8')
        body += value.encode('utf-8')
        body += b'\r\n'
    for name, (filename, content, ctype) in files.items():
        body += ('--%s\r\nContent-Disposition: form-data; name="%s"; filename="%s"\r\n'
                 'Content-Type: %s\r\n\r\n' % (boundary, name, filename, ctype)).encode('utf-8')
        body += content
        body += b'\r\n'
    body += ('--%s--\r\n' % boundary).encode('utf-8')
    return body, 'multipart/form-data; boundary=' + boundary


def call(method, path, data=None, ctype=None, auth=True, timeout=240):
    headers = {'User-Agent': UA}
    if auth:
        headers['Authorization'] = os.environ['MODRINTH_TOKEN']
    if ctype:
        headers['Content-Type'] = ctype
    request = urllib.request.Request(API + path, data=data, method=method, headers=headers)
    started = time.time()
    try:
        with urllib.request.urlopen(request, timeout=timeout) as response:
            raw = response.read()
            print('  %s %s -> %s (%.1fs)' % (method, path, response.status, time.time() - started), flush=True)
            return json.loads(raw.decode('utf-8')) if raw else {}
    except urllib.error.HTTPError as error:
        raw = error.read().decode('utf-8', 'replace')
        print('  %s %s -> %s (%.1fs): %s' % (method, path, error.code,
                                             time.time() - started, raw[:600]), flush=True)
        raise


def project_exists(slug):
    try:
        return call('GET', '/project/' + slug)
    except urllib.error.HTTPError as error:
        if error.code == 404:
            return None
        raise


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--version', default='0.1.2')
    parser.add_argument('--slug', default='scpfoundation')
    parser.add_argument('--no-submit', action='store_true')
    parser.add_argument('--dry-run', action='store_true')
    args = parser.parse_args()

    version = args.version
    jar_path = os.path.join(ROOT, 'dist', 'scpfoundation-%s.jar' % version)
    changelog_path = os.path.join(PUBLISH, 'release-notes-%s.md' % version)
    if not os.path.exists(jar_path):
        sys.exit('missing jar: ' + jar_path)
    if not os.path.exists(changelog_path):
        sys.exit('missing changelog: ' + changelog_path)

    summary = read('docs/publish/modrinth-summary.txt').strip()
    body = read('docs/publish/modrinth-description.md')
    changelog = read(os.path.relpath(changelog_path, ROOT))
    icon = read('docs/publish/icon-512.png', binary=True)
    jar = read(os.path.relpath(jar_path, ROOT), binary=True)
    print('version %s: jar %d bytes, icon %d bytes, changelog %d chars'
          % (version, len(jar), len(icon), len(changelog)), flush=True)

    if args.dry_run:
        print('dry run: would publish %s as %s on project %s' % (jar_path, version, args.slug))
        print('changelog preview:', changelog.splitlines()[0])
        return

    project = project_exists(args.slug)
    if project is None:
        data = {
            'slug': args.slug,
            'title': 'SCP Foundation',
            'description': summary,
            'body': body,
            'categories': ['adventure', 'mobs', 'worldgen'],
            'client_side': 'required',
            'server_side': 'required',
            'project_type': 'mod',
            'license_id': 'GPL-3.0-only',
            'source_url': 'https://github.com/qi-cluadld/scp-foundation',
            'issues_url': 'https://github.com/qi-cluadld/scp-foundation/issues',
            'game_versions': ['1.20.1'],
            'loaders': ['forge'],
            'initial_versions': [],
            'is_draft': True,
        }
        payload, ctype = multipart({'data': json.dumps(data, ensure_ascii=False)},
                                   {'icon': ('icon-512.png', icon, 'image/png')})
        project = call('POST', '/project', payload, ctype)
        print('created project %s (%s), status=%s'
              % (project['slug'], project['id'], project['status']), flush=True)
    else:
        print('project %s exists (%s), status=%s'
              % (project['slug'], project['id'], project['status']), flush=True)

    published = {v['version_number'] for v in call('GET', '/project/%s/version' % project['id'])}
    if version in published:
        print('version %s is already uploaded, skipping upload' % version, flush=True)
    else:
        data = {
            'name': 'SCP Foundation %s' % version,
            'version_number': version,
            'changelog': changelog,
            'dependencies': [],
            'game_versions': ['1.20.1'],
            'version_type': 'release',
            'loaders': ['forge'],
            'featured': True,
            'status': 'listed',
            'project_id': project['id'],
            'file_parts': ['file'],
        }
        payload, ctype = multipart({'data': json.dumps(data, ensure_ascii=False)},
                                   {'file': ('scpfoundation-%s.jar' % version, jar,
                                             'application/java-archive')})
        uploaded = call('POST', '/version', payload, ctype)
        print('uploaded version %s (%s)' % (uploaded['version_number'], uploaded['id']), flush=True)

    if not args.no_submit and project.get('status') == 'draft':
        call('PATCH', '/project/' + project['id'], json.dumps({'requested_status': 'approved'}).encode(),
             'application/json')
        print('requested public status (submitted for review)', flush=True)

    print('done: https://modrinth.com/mod/' + args.slug, flush=True)


if __name__ == '__main__':
    main()
