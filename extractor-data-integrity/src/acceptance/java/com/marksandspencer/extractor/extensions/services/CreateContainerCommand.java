package com.marksandspencer.extractor.extensions.services;

import com.marksandspencer.extractor.extensions.services.containers.Container;

public interface CreateContainerCommand<T extends Container> {
    T createContainer(int port);
}
